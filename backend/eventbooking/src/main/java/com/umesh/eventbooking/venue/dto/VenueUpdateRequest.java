package com.umesh.eventbooking.venue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record VenueUpdateRequest (
        @NotBlank(message = "Venue name is required")
        @Size(max = 150, message = "Venue name cannot exceed 150 characters")
        String name,
        @NotBlank(message = "Venue address is required")
        @Size(max = 500, message = "Address cannot exceed 500 characters")
        String address,
        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City cannot exceed 100 characters")
        String city,
        @NotNull(message = "Venue capacity is required")
        @Positive(message = "Venue capacity must be greater than zero")
        Integer capacity
){
}
