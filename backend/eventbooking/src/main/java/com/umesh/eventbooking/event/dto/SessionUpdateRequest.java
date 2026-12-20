package com.umesh.eventbooking.event.dto;

import com.umesh.eventbooking.venue.entity.Venue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record SessionUpdateRequest(
        @NotNull(message = "Venue is required")
        @Positive(message = "Venue id must be positive")
        Long venueId,
        @NotNull(message = "Session start time is required")
        Instant startAt,
        @NotNull(message = "Session end time is required")
        Instant endAt
) {

}
