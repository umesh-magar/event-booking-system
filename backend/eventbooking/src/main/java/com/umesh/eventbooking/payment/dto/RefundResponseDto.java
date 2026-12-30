package com.umesh.eventbooking.payment.dto;

import com.umesh.eventbooking.payment.entity.RefundStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record RefundResponseDto(
        Long id,
        Long paymentId,
        String refundReference,
        BigDecimal amount,
        RefundStatus status,
        String reason,
        Instant createdAt,
        Instant completedAt
) {
}
