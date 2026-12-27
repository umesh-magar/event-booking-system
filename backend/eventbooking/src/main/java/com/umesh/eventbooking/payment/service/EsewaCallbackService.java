package com.umesh.eventbooking.payment.service;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import com.umesh.eventbooking.payment.dto.PaymentResponse;
import com.umesh.eventbooking.payment.entity.Payment;
import com.umesh.eventbooking.payment.provider.EsewaSuccessResponse;
import com.umesh.eventbooking.payment.provider.PaymentProvider;
import com.umesh.eventbooking.payment.provider.PaymentProviderRegistry;
import com.umesh.eventbooking.payment.repository.PaymentRepository;
import com.umesh.eventbooking.payment.util.EsewaResponseDecoder;
import com.umesh.eventbooking.payment.util.EsewaSignatureUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class EsewaCallbackService {
    private  final EsewaResponseDecoder responseDecoder;
    private  final EsewaSignatureUtil signatureUtil;
    private  final PaymentRepository paymentRepository;
    private  final PaymentProviderRegistry paymentProviderRegistry;
    @Transactional
    public void handleSuccessCallBack(String encodeData){
        EsewaSuccessResponse response=responseDecoder.decode(encodeData);
        if(!signatureUtil.verifySignatureResponse(response)){
            throw new InvalidPaymentException("Invalid eSewa response signature");
        }
        if("COMPLETE".equals(response.status())){
            throw new InvalidPaymentException("Payment is not completed");
        }
        Payment payment=paymentRepository
                .findByProviderAndTransactionReference("ESEWA",response.transactionUuid())
                .orElseThrow(()->new InvalidPaymentException("Payment record not found"));
        if(payment.getAmount().compareTo(new BigDecimal(response.totalAmount()))!=0 || ! "NPR".equals(payment.getCurrency())) {
            throw new InvalidPaymentException("Payment amount r currency mismatch");
        }
        PaymentProvider provider=paymentProviderRegistry.getProvider("ESEWA");
        if(!provider.verifyPayment(
                response.transactionUuid(),
                payment.getAmount()
        )){
            throw new InvalidPaymentException("eSewa transaction verification failed");
        }

    }
}
