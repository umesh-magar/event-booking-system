package com.umesh.eventbooking.payment.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.payment.esewa")
@Validated
public record EsewaProperties(
        @NotBlank
      String productCode,
      @NotBlank
      String secretKey,
      @NotBlank
      String paymentUrl,
      @NotBlank
      String verificationUrl
) {

}
