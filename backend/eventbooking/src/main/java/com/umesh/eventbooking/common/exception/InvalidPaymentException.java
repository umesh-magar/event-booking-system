package com.umesh.eventbooking.common.exception;

import org.springframework.http.HttpStatus;

public class InvalidPaymentException extends ApiException{
    public InvalidPaymentException(String message){
        super(HttpStatus.CONFLICT,message);
    }
}
