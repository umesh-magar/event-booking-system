package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.common.exception.InvalidCredentialsException;
import com.umesh.eventbooking.users.config.JwtProperties;
import com.umesh.eventbooking.users.dto.LoginRequest;
import com.umesh.eventbooking.users.dto.LoginResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtProperties jwtProperties;
    private final JwtService jwtService;
    private final String tokenType="Bearer";
    public AuthService (AuthenticationManager authenticationManager,JwtProperties jwtProperties,JwtService jwtService){
        this.authenticationManager=authenticationManager;
        this.jwtProperties=jwtProperties;
        this.jwtService=jwtService;
    }
    public LoginResponse login(LoginRequest request){
        Authentication authentication;
        try{
             authentication= authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email().toLowerCase().trim(),
                            request.password()
                    )
            );
        }catch (AuthenticationException exception){
            throw new InvalidCredentialsException("invalid email or password");
        }
        String accessToken= jwtService.generateAccessToken(authentication);
        long expiresIn=jwtProperties.accessTokenExpirationMs();
        return new LoginResponse(
                accessToken,
                tokenType,
                expiresIn
        );
    }
}
