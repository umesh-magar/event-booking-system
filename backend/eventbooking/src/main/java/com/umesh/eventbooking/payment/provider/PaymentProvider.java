package com.umesh.eventbooking.payment.provider;

import com.umesh.eventbooking.payment.dto.PaymentVerificationResult;

import java.math.BigDecimal;

public interface PaymentProvider {
    String getProviderName();
    PaymentInitiationResult initiatePayment(
            String paymentReference,
            BigDecimal amount,
            String currency
    );
    PaymentVerificationResult verifyPayment(
            String paymentReference,
            BigDecimal expectedAmount
    );
}
