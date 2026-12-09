package com.umesh.eventbooking.users.dto;

import java.time.Instant;

public record RefreshTokenResult(
        String rawToken,
        Instant expiresAt
) {
}
