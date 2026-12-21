package com.umesh.eventbooking.ticket.service;

import com.umesh.eventbooking.common.exception.InvalidTicketTypeException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.event.entity.Event;
import com.umesh.eventbooking.event.entity.EventSession;
import com.umesh.eventbooking.event.entity.EventStatus;
import com.umesh.eventbooking.event.repository.EventRepository;
import com.umesh.eventbooking.event.repository.EventSessionRepository;
import com.umesh.eventbooking.ticket.dto.GeneralTicketTypeCreateRequest;
import com.umesh.eventbooking.ticket.dto.TicketTypeResponse;
import com.umesh.eventbooking.ticket.entity.TicketType;
import com.umesh.eventbooking.ticket.mapper.TicketTypeMapper;
import com.umesh.eventbooking.ticket.repository.TicketTypeRepository;
import com.umesh.eventbooking.venue.repository.VenueSectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketTypeService {
    private final TicketTypeRepository ticketTypeRepository;
    private  final EventSessionRepository eventSessionRepository;
    private final EventRepository eventRepository;
    private final VenueSectionRepository venueSectionRepository;
    private final TicketTypeMapper ticketTypeMapper;
    @Transactional
    public TicketTypeResponse createGeneralTicketType(Long eventId, Long sessionId, Long organizerId, GeneralTicketTypeCreateRequest request){
        EventSession session=getOwnedSession(eventId,sessionId,organizerId);
        ensureTicketTypeNameIsUnique(sessionId,request.name().trim());
        TicketType ticketType=TicketType.createGeneral(session,
                request.name(),
                request.price(),
                request.capacity(),
                request.salesStart(),
                request.salesEnd()
        );
        TicketType savedTicketType=ticketTypeRepository.save(ticketType);
        return ticketTypeMapper.toResponse(savedTicketType);

    }
    private EventSession getOwnedSession(Long eventId, Long sessionId, Long organizerId){
        Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found"));
        if(event.getStatus()== EventStatus.CANCELLED ||
        event.getStatus()==EventStatus.COMPLETED){
            throw  new InvalidTicketTypeException("Cannot manage ticket for cancelled or complete event");
        }
        return eventSessionRepository.findByIdAndEventId(sessionId,eventId).orElseThrow(()->
                new ResourceNotFoundException("Event session not found"));
    }
    private void ensureTicketTypeNameIsUnique(
            Long sessionId,
            String name
    ){
        if(ticketTypeRepository.existsBySessionIdAndNameIgnoreCase(sessionId,name)){
            throw  new InvalidTicketTypeException("A ticket type with this name is already exists in this session");
        }
    }


}
