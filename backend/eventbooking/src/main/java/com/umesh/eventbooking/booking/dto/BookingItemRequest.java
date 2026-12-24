package com.umesh.eventbooking.booking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BookingItemRequest(
        @NotNull(message = "Ticket type Id is required")
        @Positive(message = "Ticket ID must be positive")
        Long ticketTypeId,
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Long quantity
) {
}
