package com.umesh.eventbooking.payment.provider;

import java.util.Map;

public record PaymentInitiationResult(
        String providerTransactionReference,
        String redirectUrl,
        Map<String,String> formFields
) {
}
