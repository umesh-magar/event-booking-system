package com.umesh.eventbooking.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryCreateRequest(
        @NotBlank(message = "Category name is required")
        @Size(max = 100,message = "category name should not exceed 100 character")
        String name,
        @Size(max = 500, message = "descriptions message should not exceed 500 character")
        String descriptions
){
}
