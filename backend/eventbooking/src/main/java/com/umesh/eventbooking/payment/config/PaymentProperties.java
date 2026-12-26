package com.umesh.eventbooking.payment.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.payment")
@Validated
public record PaymentProperties(
        @NotBlank
        String provider,
        @NotBlank
        String currency,
        @NotBlank
        String successUrl,
        @NotBlank
        String failureUrl
) {

}
