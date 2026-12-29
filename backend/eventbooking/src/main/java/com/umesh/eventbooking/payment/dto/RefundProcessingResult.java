package com.umesh.eventbooking.payment.dto;

import com.umesh.eventbooking.payment.entity.RefundProcessingStatus;

public record RefundProcessingResult(
        RefundProcessingStatus status,
        String providerReference,
        String message
) {

}
