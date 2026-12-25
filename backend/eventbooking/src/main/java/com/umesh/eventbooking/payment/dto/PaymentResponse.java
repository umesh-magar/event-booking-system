package com.umesh.eventbooking.payment.dto;

import com.umesh.eventbooking.payment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long paymentId,
        Long bookingId,
        String provider,
        String transactionReference,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        Instant createdAt,
        Instant paidAt
){
}
