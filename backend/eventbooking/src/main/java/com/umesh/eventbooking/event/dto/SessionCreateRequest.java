package com.umesh.eventbooking.event.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record SessionCreateRequest(
        @NotNull(message = "Venue is required")
        @Positive(message = "Venue id must be positive")
        Long venueId,
        @NotNull(message = "Session start time is required")
        Instant startsAt,
        @NotNull(message = "Session end time is required")
        Instant endsAt
) {
}
