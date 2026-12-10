package com.umesh.eventbooking.common.exception;

import org.springframework.http.HttpStatus;

public class RefreshTokenReuseException extends ApiException{
    public RefreshTokenReuseException(String message){
        super(HttpStatus.UNAUTHORIZED,message);
    }
}
