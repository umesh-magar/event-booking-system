package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.common.exception.InvalidCredentialsException;
import com.umesh.eventbooking.users.dto.LoginRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

public class AuthService {
    private final AuthenticationManager authenticationManager;
    public AuthService (AuthenticationManager authenticationManager){
        this.authenticationManager=authenticationManager;
    }
    void login(LoginRequest request){
        try{
            Authentication authentication= authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email().toLowerCase().trim(),
                            request.password()
                    )
            );
        }catch (AuthenticationException exception){
            throw new InvalidCredentialsException("invalid email or password");
        }
    }
}
