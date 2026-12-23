package com.umesh.eventbooking.common.exception;

import org.springframework.http.HttpStatus;

public class InvalidBookingException extends ApiException{
    public InvalidBookingException(String message){
        super(HttpStatus.CONFLICT,message);
    }
}
