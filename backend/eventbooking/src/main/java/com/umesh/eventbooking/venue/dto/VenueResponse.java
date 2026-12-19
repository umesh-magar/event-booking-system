package com.umesh.eventbooking.venue.dto;

import java.time.Instant;

public record VenueResponse(
        Long id,
        String name,
        String address,
        String city,
        Integer capacity,
        Instant createdAt
) {
}
