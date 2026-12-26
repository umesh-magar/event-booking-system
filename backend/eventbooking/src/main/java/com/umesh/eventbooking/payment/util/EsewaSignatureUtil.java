package com.umesh.eventbooking.payment.util;

import com.umesh.eventbooking.payment.config.EsewaProperties;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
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
}
