package com.umesh.eventbooking.ticket.service;

import com.umesh.eventbooking.common.exception.InvalidTicketTypeException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.event.entity.Event;
import com.umesh.eventbooking.event.entity.EventSession;
import com.umesh.eventbooking.event.entity.EventStatus;
import com.umesh.eventbooking.event.entity.SessionStatus;
import com.umesh.eventbooking.event.repository.EventRepository;
import com.umesh.eventbooking.event.repository.EventSessionRepository;
import com.umesh.eventbooking.ticket.dto.GeneralTicketTypeCreateRequest;
import com.umesh.eventbooking.ticket.dto.ReservedTicketTypeCreateRequest;
import com.umesh.eventbooking.ticket.dto.TicketTypeResponse;
import com.umesh.eventbooking.ticket.dto.TicketTypeUpdateRequest;
import com.umesh.eventbooking.ticket.entity.TicketType;
import com.umesh.eventbooking.ticket.mapper.TicketTypeMapper;
import com.umesh.eventbooking.ticket.repository.TicketTypeRepository;
import com.umesh.eventbooking.venue.entity.VenueSection;
import com.umesh.eventbooking.venue.repository.VenueSectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    @Transactional
    public TicketTypeResponse createReservedTicketType(Long eventId, Long sessionId, Long organizerId, ReservedTicketTypeCreateRequest request){
        EventSession session=getOwnedSession(eventId,sessionId,organizerId);
        ensureTicketTypeNameIsUnique(sessionId,request.name().trim());
        VenueSection section=venueSectionRepository.findById(request.sectionId()).orElseThrow(()->
                new ResourceNotFoundException("Venue section not found"));
        if(!section.getVenue().getId().equals(
                session.getVenue().getId()
        )){
            throw new InvalidTicketTypeException("Selected session does not belong to the session venue");
        }
        TicketType ticketType=TicketType.createReserved(
                session,
                section,
                request.name().trim(),
                request.price(),
                request.salesStart(),
                request.salesEnd());
        TicketType savedTicket=ticketTypeRepository.save(ticketType);
        return ticketTypeMapper.toResponse(savedTicket);
    }
    @Transactional(readOnly = true)
    public List<TicketTypeResponse> findBySession(Long eventId,Long sessionId, Long organizerId){
        getOwnedSession(eventId,sessionId,organizerId);
        return ticketTypeRepository.findBySessionId(sessionId)
                .stream()
                .map(ticketTypeMapper::toResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public List<TicketTypeResponse> getPublicTicketTypes(Long eventId,Long sessionId){
        Event event=eventRepository.findByIdAndStatus(eventId,EventStatus.PUBLISHED).orElseThrow(()->
                new ResourceNotFoundException("Published event not found"));
        EventSession session=eventSessionRepository.findByIdAndEventId(sessionId,eventId).orElseThrow(()->
                new ResourceNotFoundException("Session not found for this event"));
        if(session.getStatus()!= SessionStatus.SCHEDULED){
            throw new ResourceNotFoundException("Available session not found");
        }
        return ticketTypeRepository.findBySessionIdAndActiveTrue(sessionId)
                .stream()
                .map(ticketTypeMapper::toResponse)
                .toList();

    }
    @Transactional
    public TicketTypeResponse updateTicketType(Long eventId, Long sessionId,Long ticketTypeId,Long organizerId, TicketTypeUpdateRequest request){
        getOwnedSession(eventId,sessionId,organizerId);
        TicketType ticketType=ticketTypeRepository.findByIdAndSessionId(ticketTypeId,sessionId).orElseThrow(()->
                new ResourceNotFoundException("Ticket Type not found for this session"));
        if(!ticketType.getName().equalsIgnoreCase(request.name().trim())
                && ticketTypeRepository.existsBySessionIdAndNameIgnoreCase(sessionId,request.name().trim())){
            throw new InvalidTicketTypeException("A ticket type with this name already exists");
        }
        ticketType.updateDetails(
                request.name().trim(),
                request.price(),
                request.salesStart(),
                request.salesEnd());
        return ticketTypeMapper.toResponse(ticketType);

    }
    @Transactional
    public TicketTypeResponse deactivateTicketType(Long eventId, Long sessionId,Long ticketTypeId, Long organizerId){
        getOwnedSession(eventId,sessionId,organizerId);
        TicketType ticketType=ticketTypeRepository.findByIdAndSessionId(ticketTypeId,sessionId).orElseThrow(()->
                 new ResourceNotFoundException("Ticket type not found"));
        ticketType.deactivate();
        return ticketTypeMapper.toResponse(ticketType);

    }
    @Transactional
    public TicketTypeResponse activateTicketType(Long eventId,  Long sessionId, Long ticketTypeId, Long organizerId){
        getOwnedSession(eventId,sessionId,organizerId);
        TicketType ticketType=ticketTypeRepository.findByIdAndSessionId(ticketTypeId,sessionId).orElseThrow(()->
                new ResourceNotFoundException("Ticket type not found"));
        ticketType.activate();
        return ticketTypeMapper.toResponse(ticketType);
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
