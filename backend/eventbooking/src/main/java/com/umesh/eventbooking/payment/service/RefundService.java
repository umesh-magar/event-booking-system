package com.umesh.eventbooking.payment.service;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.payment.entity.Payment;
import com.umesh.eventbooking.payment.entity.PaymentStatus;
import com.umesh.eventbooking.payment.entity.Refund;
import com.umesh.eventbooking.payment.repository.PaymentRepository;
import com.umesh.eventbooking.payment.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundService {
    private final PaymentRepository paymentRepository;
    private  final RefundRepository refundRepository;
    @Transactional
    public Refund requestRefund(Long paymentId, BigDecimal amount, String reason){
        Payment payment=paymentRepository.findByIdForUpdate(paymentId).orElseThrow(()->new ResourceNotFoundException("Payment not found"));
        if(payment.getStatus()!= PaymentStatus.REFUNDED
        || payment.getStatus()!=PaymentStatus.REFUND_PENDING
        |payment.getStatus()!=PaymentStatus.PARTIALLY_REFUNDED){
            throw  new InvalidPaymentException("Payment cannot be refunded");
        }
        if(amount==null|| amount.signum()<=0){
            throw  new InvalidPaymentException("Refund amount must be positive");
        }
        BigDecimal alreadyRefunded=refundRepository.calculateReservedRefundAmount(paymentId);
        BigDecimal remainingAmount=payment.getAmount().subtract(alreadyRefunded);
        if(amount.compareTo(remainingAmount)>0){
            throw new InvalidPaymentException("Refund amount exceeds remaining refundable amount");
        }
        String refundReference= UUID.randomUUID().toString();
        Refund refund=Refund.create(
                payment,
                refundReference,
                amount,
                reason
        );
        Refund savedRefund=refundRepository.save(refund);
        return savedRefund;
    }
}
