package com.umesh.eventbooking.booking.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.booking")
@Validated
public record BookingConfig(
        @Min(value = 1, message = "Hold duration must be at least 1 min")
        int holdDurationMinutes
) {
}
