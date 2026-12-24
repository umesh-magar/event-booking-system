package com.umesh.eventbooking.booking.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record BookingCreateRequest(
        @NotNull(message = "Session ID is required")
        @Positive(message = "Session ID must be positive")
        Long sessionId,
        @NotEmpty(message = "At least one ticket item is required")
        @Valid
        List<BookingItemRequest> items
) {
}
