package com.umesh.eventbooking.payment.service;


import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.payment.dto.RefundProcessingContext;
import com.umesh.eventbooking.payment.entity.Payment;
import com.umesh.eventbooking.payment.entity.Refund;
import com.umesh.eventbooking.payment.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefundProcessingService {
    private  final RefundRepository refundRepository;
    @Transactional
    public RefundProcessingContext startProcessing(Long refundId){
        Refund refund=refundRepository.findByIdForUpdate(refundId).orElseThrow(()->new ResourceNotFoundException("Refund not found"));
        refund.markProcessing();
        Payment payment=refund.getPayment();
        return new RefundProcessingContext(
                refund.getId(),
                payment.getProvider(),
                refund.getRefundReference(),
                payment.getTransactionReference(),
                refund.getAmount(),
                payment.getCurrency()
        );
    }
}
