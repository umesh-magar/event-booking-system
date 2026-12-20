package com.umesh.eventbooking.common.exception;

import org.springframework.http.HttpStatus;

public class InvalidEventSessionException extends ApiException{
   public InvalidEventSessionException(String message){
       super(HttpStatus.CONFLICT, message);
   }
}
