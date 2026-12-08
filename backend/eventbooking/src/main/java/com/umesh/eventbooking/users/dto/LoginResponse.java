package com.umesh.eventbooking.users.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
