package com.umesh.eventbooking.ticket.dto;

import com.umesh.eventbooking.ticket.entity.BookingMode;

import java.math.BigDecimal;
import java.time.Instant;

public record TicketTypeResponse(
        Long id,
        Long sessionId,
        String name,
        BookingMode bookingMode,
        BigDecimal price,
        Integer capacity,
        Integer availableQuantity,
        Instant salesStart,
        Instant salesEnd,
        boolean active
) {
}
