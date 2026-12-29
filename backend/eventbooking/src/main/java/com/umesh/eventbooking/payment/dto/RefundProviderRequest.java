package com.umesh.eventbooking.payment.dto;

import java.math.BigDecimal;

public record RefundProviderRequest(
        String refundReference,
        String transactionReference,
        BigDecimal amount,
        String currency
) {
}
