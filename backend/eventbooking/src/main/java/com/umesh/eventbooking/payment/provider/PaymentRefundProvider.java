package com.umesh.eventbooking.payment.provider;

import com.umesh.eventbooking.payment.dto.RefundProcessingResult;
import com.umesh.eventbooking.payment.dto.RefundProviderRequest;



public interface PaymentRefundProvider {
    String getProviderName();
    RefundProcessingResult processRefund(RefundProviderRequest request);

}
