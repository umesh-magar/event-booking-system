package com.umesh.eventbooking.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EventUpdateRequest (
        @NotBlank(message = "Event title is required")
        String title,
        @Size(max = 500)
        String description,
        @Size(max = 1000)
        String bannerUrl,
        @NotNull(message = "Category Id is required")
        @Positive(message = "Category Id must be positive")
        Long categoryId
){
}
