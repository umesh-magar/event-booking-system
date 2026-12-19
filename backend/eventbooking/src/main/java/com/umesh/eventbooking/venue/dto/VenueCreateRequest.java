package com.umesh.eventbooking.venue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record VenueCreateRequest(
        @NotBlank(message = "Venue name is required")
        @Size(max = 100, message = "Venue name cannot exceed 100 character")
        String name,
        @NotBlank(message = "Venue address is required")
        @Size(max = 150, message = "Venue address cannot exceed 150 character")
        String address,
        @NotBlank(message = "City name is required")
        @Size(max = 200, message = "City name cannot exceed 200 character")
        String city,
        @NotNull(message = "Venue capacity is required")
        @Positive(message = "venue capacity must be greater than zero")
        Integer capacity
) {
}
