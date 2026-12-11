package com.umesh.eventbooking.users.dto;

import java.time.Instant;

public record AuthLoginResult(
        String accessToken,
        String tokenType,
        String refreshToken,
        Instant refreshTokenExpiresAt
) {
}
