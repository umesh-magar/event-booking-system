package com.umesh.eventbooking.event.service;

import com.umesh.eventbooking.common.exception.InvalidEventSessionException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.event.dto.SessionCreateRequest;
import com.umesh.eventbooking.event.dto.SessionResponse;
import com.umesh.eventbooking.event.dto.SessionUpdateRequest;
import com.umesh.eventbooking.event.entity.Event;
import com.umesh.eventbooking.event.entity.EventSession;
import com.umesh.eventbooking.event.entity.EventStatus;
import com.umesh.eventbooking.event.entity.SessionStatus;
import com.umesh.eventbooking.event.mapper.EventSessionMapper;
import com.umesh.eventbooking.event.repository.EventRepository;
import com.umesh.eventbooking.event.repository.EventSessionRepository;
import com.umesh.eventbooking.venue.entity.Venue;
import com.umesh.eventbooking.venue.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventSessionService {
    private final EventSessionRepository eventSessionRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final EventSessionMapper eventSessionMapper;
    @Transactional
    public SessionResponse createSession(Long eventId, Long organizerId,SessionCreateRequest request){
        Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found or you are not its organizer"));
        if(event.getStatus()== EventStatus.CANCELLED ||
                event.getStatus()==EventStatus.COMPLETED){
            throw new InvalidEventSessionException("Cannot add sessions to a cancelled or completed event");
        }
        Venue venue=venueRepository.findById(request.venueId()).orElseThrow(()->
                new ResourceNotFoundException("Venue not found  with Id " + request.venueId()));
        boolean overLapping =eventSessionRepository.existsByVenueIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan(
                request.venueId(),
                SessionStatus.SCHEDULED,
                request.endsAt(),
                request.startsAt()
        );
        if(overLapping){
            throw new InvalidEventSessionException("The venue already has a scheduled session during this time");
        }
        EventSession session=eventSessionMapper.toEntity(request,event,venue);
        EventSession savedSession=eventSessionRepository.save(session);
        return eventSessionMapper.toResponse(savedSession);
    }
    @Transactional(readOnly = true)
    public List<SessionResponse> getSessionByEvent(Long eventId,Long organizerId){
          Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found or you are not its organizer"));
          return eventSessionRepository.findByEventId(eventId)
                  .stream()
                  .map(eventSessionMapper::toResponse)
                  .toList();

    }
    @Transactional(readOnly = true)
    public SessionResponse getSessionById(Long eventId, Long organizerId, Long sessionId){
        Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found or you are not its organizer"));
        EventSession session=eventSessionRepository
                .findByIdAndEventId(sessionId,eventId)
                .orElseThrow(()->
                new ResourceNotFoundException("Session not found")
        );
        return eventSessionMapper.toResponse(session);
    }
    @Transactional
    public SessionResponse updateSession(Long eventId,Long organizerId, Long sessionId, SessionUpdateRequest request){
        Event event=eventRepository.findByIdAndOrganizerId(eventId, organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found or you are not its organizer"));
        EventSession session=eventSessionRepository.findByIdAndEventId(sessionId,eventId).orElseThrow(()->
                new ResourceNotFoundException("Session not found for this event"));
        Venue venue=venueRepository.findById(request.venueId()).orElseThrow(()->
                new ResourceNotFoundException("Venue not found with this id " + request.venueId()));
        boolean overlapping=eventSessionRepository.existsByVenueIdAndStatusANdStartsAtLessThanAndEndsAtGreaterThanAndIdNot(
                venue.getId(),
                SessionStatus.SCHEDULED,
                request.endAt(),
                request.startAt(),
                session.getId()
        );
        if(overlapping){
            throw new InvalidEventSessionException("The venue already has a scheduled session during this time");
        }
        session.updateDetails(request.startAt(),request.endAt(),venue);
        return eventSessionMapper.toResponse(session);
    }
    @Transactional
    public SessionResponse completeSession(Long eventId, Long organizerId, Long sessionId){
        Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found or you are not organizer"));
        EventSession session=eventSessionRepository.findByIdAndEventId(sessionId,eventId).orElseThrow(()->
                new ResourceNotFoundException("Session not found for this event"));
        session.complete();;
        return eventSessionMapper.toResponse(session);
    }
    @Transactional
    public SessionResponse cancelSession(Long eventId, Long organizerId, Long sessionId){
        Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found or you are not its organizer"));
        EventSession session=eventSessionRepository.findByIdAndEventId(sessionId, eventId).orElseThrow(()->
                new ResourceNotFoundException("Session not found for this event"));
        session.cancel();
        return eventSessionMapper.toResponse(session);
    }
    @Transactional(readOnly = true)
    public List<SessionResponse> getPublicSessionByEvent(Long eventId){
        Event event=eventRepository.findByIdAndStatus(eventId, EventStatus.PUBLISHED).orElseThrow(()->
                new ResourceNotFoundException("Published event not found "));
        return eventSessionRepository.findByEventIdAndStatusOrderByStartsAtAsc(eventId,SessionStatus.SCHEDULED)
                .stream()
                .map(eventSessionMapper::toResponse)
                .toList();
    }

}
