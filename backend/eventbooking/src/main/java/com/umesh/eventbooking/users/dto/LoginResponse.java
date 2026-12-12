package com.umesh.eventbooking.users.dto;

import java.time.Instant;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
