package com.umesh.eventbooking.booking.service;

import com.umesh.eventbooking.booking.config.BookingConfig;
import com.umesh.eventbooking.booking.mapper.BookingMapper;
import com.umesh.eventbooking.booking.repository.BookingItemRepository;
import com.umesh.eventbooking.booking.repository.BookingRepository;
import com.umesh.eventbooking.common.exception.InvalidBookingException;
import com.umesh.eventbooking.common.exception.InvalidEventSessionException;
import com.umesh.eventbooking.common.exception.InvalidTicketTypeException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.event.entity.EventSession;
import com.umesh.eventbooking.event.entity.EventStatus;
import com.umesh.eventbooking.event.entity.SessionStatus;
import com.umesh.eventbooking.event.repository.EventSessionRepository;
import com.umesh.eventbooking.ticket.entity.BookingMode;
import com.umesh.eventbooking.ticket.entity.TicketType;
import com.umesh.eventbooking.ticket.repository.TicketTypeRepository;
import com.umesh.eventbooking.users.entity.User;
import com.umesh.eventbooking.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.apache.bcel.generic.InstructionList;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private  final EventSessionRepository eventSessionRepository;
    private  final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private  final BookingConfig bookingProperties;

    private User getCustomer(Long userId){
        return  userRepository.findById(userId).orElseThrow(()->
                new ResourceNotFoundException("User not found"));
    }
    private EventSession getBookableSession(Long sessionId){
        EventSession session=eventSessionRepository.findById(sessionId).orElseThrow(()->new ResourceNotFoundException("Event session not found"));
        if(session.getEvent().getStatus()!= EventStatus.PUBLISHED){
            throw new InvalidBookingException("This event is not available for booking");
        }
        if(session.getStatus()!= SessionStatus.SCHEDULED){
            throw new InvalidBookingException("This event session is not available for booking");
        }
        if(!session.getStartsAt().isAfter(Instant.now())){
            throw new InvalidBookingException("Booking is not available because session has already started");
        }
        return session;
    }
    private TicketType getBookableTicketType(Long ticketTypeId,Long sessionId){
        TicketType ticketType=ticketTypeRepository.findByIdAndSessionId(ticketTypeId,sessionId).orElseThrow(()->
                 new ResourceNotFoundException("Ticket type not found"));
        if(!ticketType.isActive()){
            throw new InvalidTicketTypeException("This ticket is not active");
        }
        if(ticketType.getSalesStart()!=null && Instant.now().isBefore(ticketType.getSalesStart())){
            throw  new InvalidBookingException("Ticket sales have not started");
        }
        if(ticketType.getSalesEnd()!=null && Instant.now().isAfter(ticketType.getSalesEnd())){
            throw new InvalidBookingException("Ticket sales have ended");
        }
        if(ticketType.getBookingMode()!= BookingMode.GENERAL){
            throw new InvalidBookingException("Reserved seating requires seat selection");
        }
        return ticketType;
    }

}
