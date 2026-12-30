package com.umesh.eventbooking.payment.provider;

import com.umesh.eventbooking.payment.dto.RefundProcessingResult;
import com.umesh.eventbooking.payment.dto.RefundProviderRequest;
import com.umesh.eventbooking.payment.entity.RefundProcessingStatus;
import org.springframework.stereotype.Component;

@Component
public class EsewaRefundProvider implements  PaymentRefundProvider {


    @Override
    public String getProviderName() {
        return "ESEWA";
    }

    @Override
    public RefundProcessingResult processRefund(RefundProviderRequest request) {
        return new RefundProcessingResult(
                RefundProcessingStatus.REQUIRE_MANUAL_ACTION,
                null,
                "Refund must be processed through the esewa Merchant Dashboard"
        );
    }
}
