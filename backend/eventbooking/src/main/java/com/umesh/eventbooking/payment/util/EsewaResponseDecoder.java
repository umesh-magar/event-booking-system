package com.umesh.eventbooking.payment.util;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import com.umesh.eventbooking.payment.provider.EsewaSuccessResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.Base64;

@Component
@RequiredArgsConstructor
public class EsewaResponseDecoder {
    private final ObjectMapper objectMapper;
    public EsewaSuccessResponse decode(String encodedData){
        if(encodedData==null || encodedData.isBlank()){
            throw new InvalidPaymentException("eSewa response data missing");
        }
        try{
            byte[] decodeBytes= Base64.getDecoder().decode(encodedData);
            return  objectMapper.readValue(
                    decodeBytes,EsewaSuccessResponse.class
            );
        }catch (IllegalArgumentException ex){
            throw  new InvalidPaymentException("Invalid eSewa response data");
        }

    }
}
