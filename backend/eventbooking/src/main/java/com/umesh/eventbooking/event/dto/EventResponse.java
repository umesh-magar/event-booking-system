package com.umesh.eventbooking.event.dto;

import com.umesh.eventbooking.event.entity.EventStatus;

import java.time.Instant;

public record EventResponse(
        Long id,
        String title,
        String descriptions,
        String bannerUrl,
        EventStatus status,
        Long organizerId,
        Long categoryId,
        String categoryName,
        Instant createdAt,
        Instant updatedAt
) {
}
