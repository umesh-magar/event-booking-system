package com.umesh.eventbooking.common.exception;

import org.springframework.http.HttpStatus;

public class InvalidTicketTypeException extends ApiException{
    public InvalidTicketTypeException(String message){
        super(HttpStatus.BAD_REQUEST,message);
    }
}
