package com.umesh.eventbooking.booking.dto;

import java.math.BigDecimal;

public record BookingItemResponse(
        Long bookingItemId,
        Long ticketTypeId,
        String ticketTypeName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subTotal
) {
}
