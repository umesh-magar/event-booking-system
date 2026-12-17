package com.umesh.eventbooking.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EventCreateRequest(
        @NotBlank(message = "Event title is required")
        @Size(max = 200, message = "Title cannot exceed 200 characters")
        String title,
        @Size(max = 500,message = "Descriptions cannot exceed 500 characters")
        String descriptions,
        @Size(max = 1000, message = "BannerUrl cannot exceed 1000 characters")
        String bannerUrl,
        @NotNull(message = "Category ID is required")
        @Positive(message = "Category ID must be positive")
        Long categoryId
) {
}
