package com.umesh.eventbooking.payment.util;

import com.umesh.eventbooking.payment.config.EsewaProperties;
import com.umesh.eventbooking.payment.provider.EsewaSuccessResponse;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

public class EsewaSignatureUtil {
    private  final EsewaProperties properties;
    public EsewaSignatureUtil (EsewaProperties properties){
        this.properties=properties;
    }
    public String generateSignature(String message){
        try{
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey= new SecretKeySpec(
                    properties.secretKey().getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );
            mac.init(secretKey);
            byte[] hash=mac.doFinal(
                    message.getBytes(StandardCharsets.UTF_8)
            );
            return Base64.getEncoder().encodeToString(hash);
        }catch (GeneralSecurityException ex){
            throw new IllegalStateException("Unable to generate esewa signature", ex);
        }
    }
    public String generatePaymentMessage(String totalAmount, String transactionUUid){
        return "total_amount=" + totalAmount
                + ",transaction_uuid=" + transactionUUid
                +",product_code=" + properties.productCode();

    }
    public boolean verifySignatureResponse(EsewaSuccessResponse response){
        if(response==null || response.signFieldNames()==null || response.signature()==null){
            return false;
        }
        String expectedFields="transaction_code, status, total_amount, transaction_uuid,product_code,signed_field_names";
        String message="transaction_code=" + response.transactionCode()
                        +",status=" + response.status()
                        +",total_amount" + response.totalAmount()
                        +",transaction_uuid" + response.transactionUuid()
                        +",product_code=" + response.productCode()
                        +",signed_field_names=" + response.signFieldNames();
        try{
            String expectedSignature=generateSignature(message);
            byte[] expected=Base64.getDecoder().decode(expectedSignature);
            byte[] received=Base64.getDecoder().decode(response.signature());
            return MessageDigest.isEqual(expected,received);
        }catch (IllegalStateException exception){
            return false;
        }
    }
}
