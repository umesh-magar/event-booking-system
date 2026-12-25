package com.umesh.eventbooking.payment.provider;

import java.math.BigDecimal;

public interface PaymentProvider {
    String getProviderName();
    PaymentInitiationResult initiatePayment(
            String paymentReference,
            BigDecimal amount,
            String currency
    );
    boolean verifyPayment(
            String paymentReference,
            String providerTransactionReference
    );
}
