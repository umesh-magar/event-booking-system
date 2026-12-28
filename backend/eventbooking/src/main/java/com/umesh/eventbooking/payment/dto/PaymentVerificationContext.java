package com.umesh.eventbooking.payment.dto;

import java.math.BigDecimal;

public record PaymentVerificationContext(
        Long paymentId,
        BigDecimal amount,
        String currency
) {
}
