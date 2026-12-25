package com.umesh.eventbooking.booking.service;

import com.umesh.eventbooking.booking.config.BookingConfig;
import com.umesh.eventbooking.booking.dto.BookingCreateRequest;
import com.umesh.eventbooking.booking.dto.BookingItemRequest;
import com.umesh.eventbooking.booking.dto.BookingResponse;
import com.umesh.eventbooking.booking.entity.Booking;
import com.umesh.eventbooking.booking.entity.BookingItem;
import com.umesh.eventbooking.booking.entity.BookingStatus;
import com.umesh.eventbooking.booking.mapper.BookingMapper;
import com.umesh.eventbooking.booking.repository.BookingItemRepository;
import com.umesh.eventbooking.booking.repository.BookingRepository;
import com.umesh.eventbooking.common.exception.InvalidBookingException;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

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
    private String generateBookingReference(){
        byte[] randomBytes= new byte[8];
        SecureRandom random= new SecureRandom();
        random.nextBytes(randomBytes);
        return "BK-" + java.util.HexFormat.of().withUpperCase().formatHex(randomBytes);
    }
    @Transactional
    public BookingResponse createBooking(Long userId, BookingCreateRequest request){
        User user=getCustomer(userId);
        EventSession session=getBookableSession(request.sessionId());
        BigDecimal totalAmount=BigDecimal.ZERO;
        List<TicketType> ticketTypes=new ArrayList<>();
        for(BookingItemRequest itemRequest: request.items()){
            TicketType ticketType=getBookableTicketType(
                    itemRequest.ticketTypeId(),
                    request.sessionId()
            );
            totalAmount=totalAmount.add(
                    ticketType.getPrice().multiply(
                            BigDecimal.valueOf(itemRequest.quantity())
                    )
            );
            ticketTypes.add(ticketType);
        }
        Instant expiresAt=Instant.now().plus(bookingProperties.holdDurationMinutes(), ChronoUnit.MINUTES);
        Booking createBooking= Booking.create(generateBookingReference(),user,session,totalAmount,expiresAt);
        Booking savedBooking=bookingRepository.save(createBooking);
        for(int i=0; i<request.items().size(); i++){
            BookingItemRequest itemRequest=request.items().get(i);
            TicketType ticketType=ticketTypes.get(i);
            int updateRows=ticketTypeRepository.reserveGeneralAdmission(
                    ticketType.getId(),
                    itemRequest.quantity(),
                    BookingMode.GENERAL
            );
            if(updateRows==0){
                throw  new InvalidBookingException("NOt enough ticket available for " + ticketType.getName());
            }
            BookingItem bookingItem= BookingItem.create(savedBooking,ticketType, itemRequest.quantity());
            bookingItemRepository.save(bookingItem);
            savedBooking.addItem(bookingItem);
        }
        return  bookingMapper.toResponse(savedBooking);

    }
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId, Long userId){
         Booking booking= bookingRepository.findByIdAndUserId(bookingId,userId).orElseThrow(()->
                new ResourceNotFoundException("Booking not found"));
         return bookingMapper.toResponse(booking);
    }
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(Long userId){
        List<Booking> bookings=bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return bookings
                .stream()
                .map(bookingMapper::toResponse)
                .toList();
    }
   @Transactional
    public BookingResponse cancelBooking(Long userId, Long bookingId){
        Booking booking=bookingRepository.findByIdAndUserId(bookingId,userId).orElseThrow(()->
                new ResourceNotFoundException("Booking not found"));
        if(booking.getStatus()!= BookingStatus.PENDING_PAYMENT){
            throw new InvalidBookingException("Only pending booking can be cancelled");
        }
        for(BookingItem item: booking.getItems()){
            TicketType ticketType=item.getTicketType();
            int updateRows=ticketTypeRepository.releaseGeneralAdmission(
                    ticketType.getId(),
                    item.getQuantity(),
                    BookingMode.GENERAL
            );
            if(updateRows==0){
                throw new InvalidBookingException("Unable to release reserved ticket inventory");
            }
        }
       booking.cancel();
       return bookingMapper.toResponse(booking);
    }

}
