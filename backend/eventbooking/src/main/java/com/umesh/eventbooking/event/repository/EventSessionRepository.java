package com.umesh.eventbooking.event.repository;

import com.umesh.eventbooking.event.entity.EventStatus;
import com.umesh.eventbooking.event.entity.EventSession;
import com.umesh.eventbooking.event.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventSessionRepository extends JpaRepository<EventSession, Long> {
    List<EventSession> findByEventId(Long eventId);
    List<EventSession>findByEventIdAndStatus(Long eventId, EventStatus status);
    Optional<EventSession>findByIdAndEventId(Long sessionId, Long eventId);
    boolean existsByVenueIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan(
            Long venueId,
            SessionStatus status,
            Instant requestedEnd,
            Instant requestedStart
    );
    boolean existsByVenueIdAndStatusANdStartsAtLessThanAndEndsAtGreaterThanAndIdNot(
            Long venueId,
            SessionStatus status,
            Instant requestedEnd,
            Instant requestedStart,
            Long sessionId
    );
    List<EventSession> findByEventIdAndStatusOrderByStartsAtAsc(Long eventId, SessionStatus status);

}
