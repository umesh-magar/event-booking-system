package com.umesh.eventbooking.event.dto;

import com.umesh.eventbooking.event.entity.SessionStatus;

import java.time.Instant;

public record SessionResponse(
        Long sessionId,
        Long eventId,
        Long venueId,
        String venueName,
        Instant startsAt,
        Instant endsAt,
        SessionStatus status,
        Instant createdAt
) {
}
