package com.umesh.eventbooking.payment.service;

import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.payment.dto.PaymentVerificationContext;
import com.umesh.eventbooking.payment.dto.PaymentVerificationResult;
import com.umesh.eventbooking.payment.entity.Payment;
import com.umesh.eventbooking.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentLookUpService {
    private  final PaymentRepository paymentRepository;
    @Transactional(readOnly = true)
    public PaymentVerificationContext findForVerification(String provider,String transactionUuid){
        Payment payment=paymentRepository.findByProviderAndTransactionReference(provider,transactionUuid).orElseThrow(()->
                new ResourceNotFoundException("Payment not found"));
        return new PaymentVerificationContext(
                payment.getId(),
                payment.getAmount(),
                payment.getCurrency()
        );
    }

}
