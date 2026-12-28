package com.umesh.eventbooking.payment.dto;

import com.umesh.eventbooking.payment.entity.PaymentVerificationStatus;

import java.math.BigDecimal;

public record PaymentVerificationResult(
        PaymentVerificationStatus status,
        String providerTransactionReference,
        BigDecimal amount
) {

}
