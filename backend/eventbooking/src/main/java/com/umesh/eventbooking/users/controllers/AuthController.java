package com.umesh.eventbooking.users.controllers;

import com.umesh.eventbooking.users.dto.AuthLoginResult;
import com.umesh.eventbooking.users.dto.LoginRequest;
import com.umesh.eventbooking.users.dto.LoginResponse;
import com.umesh.eventbooking.users.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService=authService;
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest httpRequest, HttpServletResponse httpResponse){
        AuthLoginResult result=authService.login(loginRequest,httpRequest.getHeader("User-Agent"));
        ResponseCookie refreshCookie=ResponseCookie.from("refresh_token",result.refreshToken())
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(Duration.between(Instant.now(),result.refreshTokenExpiresAt())).build();
        httpResponse.addHeader(HttpHeaders.SET_COOKIE,refreshCookie.toString());
        LoginResponse response=new LoginResponse(
                result.accessToken(),
                "Bearer",
                900000
        );
        return ResponseEntity.ok(response);
    }

}
