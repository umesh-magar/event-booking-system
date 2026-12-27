package com.umesh.eventbooking.payment.provider;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import com.umesh.eventbooking.common.exception.InvalidTokenException;
import com.umesh.eventbooking.payment.config.EsewaProperties;
import com.umesh.eventbooking.payment.config.PaymentProperties;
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
    public boolean verifyPayment(String paymentReference, BigDecimal expectedAmount) {
     try{
         RestClient restClient=restClientBuilder.build();
         EsewaStatusResponse response=restClient.get()
                 .uri(esewaProperties.verificationUrl() +
                         "?product_code={product_code}" +
                         "?total_amount={total_amount}" +
                         "&transaction_uuid={uuid}",
                         esewaProperties.productCode(),
                         expectedAmount.setScale(2).toPlainString(),
                         paymentReference)
                 .retrieve()
                 .body((EsewaStatusResponse.class));
         return response!=null
                 && "COMPLETE".equals(response.status())
                 && paymentReference.equals(response.transactionUuid())
                 && esewaProperties.productCode().equals(response.productCode())
                 && expectedAmount.compareTo(response.totalAmount())==0
                 && response.referenceId()!=null
                 && !response.referenceId().isBlank();
     }catch (RestClientException | ArithmeticException ex){
         return false;
     }
    }
}
