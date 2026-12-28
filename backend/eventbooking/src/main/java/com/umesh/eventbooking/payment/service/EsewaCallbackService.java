package com.umesh.eventbooking.payment.service;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import com.umesh.eventbooking.payment.dto.PaymentResponse;
import com.umesh.eventbooking.payment.dto.PaymentVerificationContext;
import com.umesh.eventbooking.payment.dto.PaymentVerificationResult;
import com.umesh.eventbooking.payment.entity.Payment;
import com.umesh.eventbooking.payment.entity.PaymentVerificationStatus;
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
    private final PaymentConfirmationService paymentConfirmationService;
    private  final PaymentLookUpService paymentLookUpService;
    @Transactional
    public void handleSuccessCallBack(String encodeData){
        EsewaSuccessResponse response=responseDecoder.decode(encodeData);
        if(!signatureUtil.verifySignatureResponse(response)){
            throw new InvalidPaymentException("Invalid eSewa response signature");
        }
        PaymentVerificationContext context=paymentLookUpService.findForVerification("ESEWA",response.transactionUuid());
        BigDecimal callBackAmount=new BigDecimal( response.totalAmount());
        if(callBackAmount.compareTo(context.amount())!=0){
            throw new InvalidPaymentException("PaymentAmount does not match");
        }
        PaymentVerificationResult result=paymentProviderRegistry.getProvider("ESEWA").verifyPayment(response.transactionUuid(),context.amount());
        if(result.status()!=PaymentVerificationStatus.SUCCEEDED){
            return;
        }
        if(result.providerTransactionReference()==null
        ||result.amount().compareTo(context.amount())!=0){
            throw new InvalidPaymentException("esewa verification details are invalid");
        }
        paymentConfirmationService.confirmPayment(
                context.paymentId(),
                result.providerTransactionReference()
        );
    }
}
