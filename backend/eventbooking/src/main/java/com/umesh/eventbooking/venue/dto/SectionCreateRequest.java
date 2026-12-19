package com.umesh.eventbooking.venue.dto;

import com.umesh.eventbooking.venue.entity.SectionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SectionCreateRequest(
        @NotBlank(message = "Section name is required")
        @Size(max = 100, message = "Section  name cannot exceed 100 character")
        String name,
        @NotNull(message = "Section type is required")
        SectionType sectionType
) {
}
