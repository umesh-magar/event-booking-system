package com.umesh.eventbooking.users.dto;

import java.time.Instant;

public record AuthLoginResult(
        String accessToken,
        String refreshToken,
        Instant refreshTokenExpiresAt
) {
}
