package com.umesh.eventbooking.booking.dto;

import com.umesh.eventbooking.booking.entity.BookingItem;
import com.umesh.eventbooking.booking.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BookingResponse(
        Long bookingId,
        String bookingReference,
        Long sessionId,
        String eventTitle,
        BookingStatus status,
        BigDecimal totalAmount,
        Instant expiresAt,
        List<BookingItemResponse> items,
        Instant createdAt
) {
}
