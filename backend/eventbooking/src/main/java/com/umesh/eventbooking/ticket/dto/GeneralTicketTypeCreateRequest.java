package com.umesh.eventbooking.ticket.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public record GeneralTicketTypeCreateRequest(
        @NotBlank(message = "Ticket name is required")
        @Size(max = 100,message = "Ticket name cannot exceed 100 character")
        String name,
        @NotNull(message = "Ticket type is required")
        @DecimalMin(value = "0.00", message = "Price cannot be negative")
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,
        @NotNull(message = "Capacity is required")
        @Positive(message = "Capacity must be greater than zero")
        Integer capacity,
        Instant salesStart,
        Instant salesEnd
) {
}
