package com.umesh.eventbooking.ticket.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public record ReservedTicketTypeCreateRequest(
        @NotBlank(message = "Ticket name is required")
        @Size(max = 100)
        String name,
        @NotNull(message = "Section ID is required")
        @Positive(message = "Section ID must be positive")
        Long sectionId,
        @NotNull(message = "Ticket price is required")
        @DecimalMin(value = "0.00", message = "Price cannot be negative")
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,
        Instant salesStart,
        Instant salesEnd

){
}
