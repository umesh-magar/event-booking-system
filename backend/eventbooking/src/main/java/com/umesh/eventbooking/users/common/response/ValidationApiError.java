package com.umesh.eventbooking.users.common.response;

import java.time.Instant;
import java.util.Map;

public record ValidationApiError(
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors,
        String path,
        Instant timestamp
) {
}
