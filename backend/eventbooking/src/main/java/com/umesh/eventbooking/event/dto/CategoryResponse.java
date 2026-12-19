package com.umesh.eventbooking.event.dto;

import java.time.Instant;

public record CategoryResponse (
        Long categoryIdd,
        String name,
        String descriptions,
        Instant createdAt
){
}
