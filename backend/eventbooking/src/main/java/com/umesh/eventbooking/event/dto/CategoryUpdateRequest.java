package com.umesh.eventbooking.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryUpdateRequest(
        @NotBlank(message = "Category name is required")
        @Size(max = 100)
        String name,
        @Size(max = 500)
        String descriptions
) {

}
