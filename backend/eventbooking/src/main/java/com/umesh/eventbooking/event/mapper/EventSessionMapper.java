package com.umesh.eventbooking.event.mapper;

import com.umesh.eventbooking.event.dto.SessionCreateRequest;
import com.umesh.eventbooking.event.dto.SessionResponse;
import com.umesh.eventbooking.event.entity.Event;
import com.umesh.eventbooking.event.entity.EventSession;
import com.umesh.eventbooking.venue.entity.Venue;
import org.springframework.stereotype.Component;

@Component
public class EventSessionMapper {
    public EventSession toEntity(SessionCreateRequest request, Event event, Venue venue){
        return EventSession.create(
                event,
                venue,
                request.startsAt(),
                request.endsAt());
    }
    public SessionResponse toResponse(EventSession session){
        return new SessionResponse(
                session.getId(),
                session.getEvent().getId(),
                session.getVenue().getId(),
                session.getVenue().getName(),
                session.getStartsAt(),
                session.getEndsAt(),
                session.getStatus(),
                session.getCreatedAt()
        );
    }
}
