package com.umesh.eventbooking.payment.service;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.payment.dto.RefundProcessingResult;
import com.umesh.eventbooking.payment.dto.RefundProviderRequest;
import com.umesh.eventbooking.payment.dto.RefundRequestDto;
import com.umesh.eventbooking.payment.dto.RefundResponseDto;
import com.umesh.eventbooking.payment.entity.*;
import com.umesh.eventbooking.payment.mapper.RefundMapper;
import com.umesh.eventbooking.payment.provider.PaymentRefundProvider;
import com.umesh.eventbooking.payment.provider.RefundProviderRegistry;
import com.umesh.eventbooking.payment.repository.PaymentRepository;
import com.umesh.eventbooking.payment.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundService {
    private final PaymentRepository paymentRepository;
    private  final RefundRepository refundRepository;
    private  final RefundMapper refundMapper;
    private final RefundProviderRegistry refundProviderRegistry;
    @Transactional
    public RefundResponseDto requestRefund(Long paymentId, RefundRequestDto request){
        Payment payment=paymentRepository.findByIdForUpdate(paymentId).orElseThrow(()->new ResourceNotFoundException("Payment not found"));
        if(payment.getStatus()!= PaymentStatus.REFUNDED
        || payment.getStatus()!=PaymentStatus.REFUND_PENDING
        |payment.getStatus()!=PaymentStatus.PARTIALLY_REFUNDED){
            throw  new InvalidPaymentException("Payment cannot be refunded");
        }
        if(request.amount()==null|| request.amount().signum()<=0){
            throw  new InvalidPaymentException("Refund amount must be positive");
        }
        BigDecimal alreadyRefunded=refundRepository.calculateReservedRefundAmount(paymentId);
        BigDecimal remainingAmount=payment.getAmount().subtract(alreadyRefunded);
        if(request.amount().compareTo(remainingAmount)>0){
            throw new InvalidPaymentException("Refund amount exceeds remaining refundable amount");
        }
        String refundReference= UUID.randomUUID().toString();
        Refund refund=Refund.create(
                payment,
                refundReference,
                request.amount(),
                request.reason()
        );
        Refund savedRefund=refundRepository.save(refund);
        return refundMapper.toResponse(savedRefund);
    }
    public List<RefundResponseDto> getRefunds(Long paymentId){
        return  refundRepository.findByPaymentId(paymentId).stream().map(refundMapper::toResponse).toList();

    }
    @Transactional
    public RefundResponseDto processRefund(Long refundId){
        Refund refund=refundRepository.findById(refundId).orElseThrow(()->new ResourceNotFoundException("Refund not found"));
        refund.markProcessing();
        Payment payment=refund.getPayment();
        PaymentRefundProvider provider=refundProviderRegistry.getProvider(payment.getProvider());
        RefundProviderRequest request=new RefundProviderRequest(refund.getRefundReference(),
                refund.getPayment().getTransactionReference(), refund.getAmount(),payment.getCurrency());
        RefundProcessingResult result=provider.processRefund(request);
        if(result.status()== RefundProcessingStatus.REQUIRE_MANUAL_ACTION){
            refund.markRequiresManualAction();
        } else if (result.status()==RefundProcessingStatus.FAILED) {
            refund.markFailed();
        }
        return refundMapper.toResponse(refund);
    }


}
