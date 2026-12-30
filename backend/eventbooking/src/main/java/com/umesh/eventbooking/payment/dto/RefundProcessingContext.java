package com.umesh.eventbooking.payment.dto;

import java.math.BigDecimal;

public record RefundProcessingContext(
        Long refundId,
        String provider,
        String refundReference,
        String transactionReference,
        BigDecimal amount,
        String currency
) {
}
