package com.umesh.eventbooking.payment.provider;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import com.umesh.eventbooking.common.exception.InvalidTokenException;
import com.umesh.eventbooking.payment.config.EsewaProperties;
import com.umesh.eventbooking.payment.config.PaymentProperties;
import com.umesh.eventbooking.payment.dto.PaymentVerificationResult;
import com.umesh.eventbooking.payment.entity.PaymentVerificationStatus;
import com.umesh.eventbooking.payment.util.EsewaSignatureUtil;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

public class EsewaPaymentProvider implements PaymentProvider{
    private final EsewaProperties esewaProperties;
    private final EsewaSignatureUtil util;
    private  final PaymentProperties properties;
    private final RestClient.Builder restClientBuilder;
    public EsewaPaymentProvider(EsewaProperties esewaProperties, EsewaSignatureUtil util, PaymentProperties properties, RestClient.Builder restClientBuilder){
        this.esewaProperties=esewaProperties;
        this.util=util;
        this.properties=properties;
        this.restClientBuilder=restClientBuilder;
    }

    @Override
    public String getProviderName() {
        return "ESEWA";
    }

    @Override
    public PaymentInitiationResult initiatePayment(String paymentReference, BigDecimal amount, String currency) {
        if(!"NPR".equals(currency)){
            throw new InvalidPaymentException("esewa payment  currently  supports the NPR only");
        }
        if(amount==null || amount.signum()<=0){
            throw new InvalidPaymentException("Payment amount must be greater than zero");
        }
        if(paymentReference==null || paymentReference.matches("[A-Za-z0-9-]+")){
            throw new InvalidPaymentException("Invalid payment reference");
        }
        String formatedAmount=amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString();
        String transactionUuid=paymentReference;
        String message=util.generatePaymentMessage(formatedAmount,transactionUuid);
        String signature=util.generateSignature(message);
        Map<String ,String > fields=new LinkedHashMap<>();
        fields.put("amount",formatedAmount);
        fields.put("tax_amount","0");
        fields.put("product_service_charge","0");
        fields.put("product_delivery_charge","0");
        fields.put("total_amount",formatedAmount);
        fields.put("transaction_uuid", transactionUuid);
        fields.put("product_code",esewaProperties.productCode());
        fields.put("success_url", properties.successUrl());
        fields.put("failure_url",properties.failureUrl());
        fields.put("Signed_field_names","total_amount, transaction_uuid, product_code");
        fields.put("signature",signature);
        return new PaymentInitiationResult(
                transactionUuid,
                esewaProperties.paymentUrl(),
                fields
        );
    }

    @Override
    public PaymentVerificationResult verifyPayment(String paymentReference, BigDecimal expectedAmount) {
     try{
         RestClient restClient=restClientBuilder.build();
         EsewaStatusResponse response=restClient.get()
                 .uri(uriBuilder->uriBuilder
                                 .path(esewaProperties.verificationUrl())
                                 .queryParam("product_code",esewaProperties.productCode())
                                 .queryParam("total_amount",expectedAmount.toPlainString())
                                 .queryParam("transaction_uuid", paymentReference)
                                 .build())
                                 .retrieve()
                                 .body(EsewaStatusResponse.class);
         if(response==null){
             return unknownResult();
         }
         if(!paymentReference.equals(response.transactionUuid())
                 || !esewaProperties.productCode().equals(response.productCode())
                 || response.totalAmount().compareTo(expectedAmount)!=0
         ){
             return unknownResult();
         }
         PaymentVerificationStatus status=switch (response.status()){
             case "COMPLETE"->PaymentVerificationStatus.SUCCEEDED;
             case "PENDING"->PaymentVerificationStatus.PENDING;
             case "FULL_REFUND","PARTIAL_REFUND"->PaymentVerificationStatus.REFUNDED;
             case "CANCEL","NOT_FOUND"->PaymentVerificationStatus.FAILED;
             default -> PaymentVerificationStatus.UNKNOWN;
         };
         return new PaymentVerificationResult(
                 status,
                 response.referenceId(),
                 response.totalAmount()
         );
     }catch (RestClientException ex) {
         return unknownResult();
     }
    }
    private PaymentVerificationResult unknownResult(){
        return new PaymentVerificationResult(
                PaymentVerificationStatus.UNKNOWN,
                null,
                null
        );
    }
}
