package com.umesh.eventbooking.users.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.refresh-token")
@Validated
public record RefreshTokenProperties (
        @Min(1)
      long expirationDays
){

}
