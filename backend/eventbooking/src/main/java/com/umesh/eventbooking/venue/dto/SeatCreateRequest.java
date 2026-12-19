package com.umesh.eventbooking.venue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SeatCreateRequest(
        @NotBlank(message = "Seat row is required")
        @Size(max = 10, message = "Seat row cannot exceed 10 character")
        String seatRow,
        @NotNull(message = "Seat number is required")
        @Positive(message = "Seat number must be greater than zero")
        Integer seatNumber
) {
}
