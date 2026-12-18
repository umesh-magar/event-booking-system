package com.umesh.eventbooking.common.exception;

import org.springframework.http.HttpStatus;

public class InvalidEventStateException extends ApiException{
    public InvalidEventStateException(String message){
        super(HttpStatus.CONFLICT,message);
    }

}
