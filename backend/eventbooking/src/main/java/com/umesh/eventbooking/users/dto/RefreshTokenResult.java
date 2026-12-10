package com.umesh.eventbooking.users.dto;

import java.time.Instant;

public record RefreshTokenResult(
        Long userId,
        String rawToken,
        Instant expiresAt
) {
}
