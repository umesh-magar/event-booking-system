package com.umesh.eventbooking.users.controllers;

import com.umesh.eventbooking.users.dto.AuthLoginResult;
import com.umesh.eventbooking.users.dto.LoginRequest;
import com.umesh.eventbooking.users.dto.LoginResponse;
import com.umesh.eventbooking.users.entity.UserPrincipal;
import com.umesh.eventbooking.users.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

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
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(name = "refresh_token",required = false)
            String refreshToken,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ){
        AuthLoginResult result=authService.refresh(refreshToken,httpRequest.getHeader("User_Agent"));
        ResponseCookie refreshCookie=ResponseCookie.from("refresh_token",result.refreshToken())
                .httpOnly(true)
                .secure(false)
                .sameSite("lax")
                .path("/api/v1/auth")
                .maxAge(Duration.between(Instant.now(),result.refreshTokenExpiresAt()))
                .build();
        httpResponse.addHeader(HttpHeaders.SET_COOKIE,refreshCookie.toString());
        return ResponseEntity.ok(new LoginResponse(result.accessToken(),"Bearer",900000));

    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = "refresh_token",required = false)String refreshToken ,HttpServletResponse response){
        authService.logout(refreshToken);
        ResponseCookie clearCookie=ResponseCookie.from("refresh_token","")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("api/v1/auth")
                .maxAge(Duration.ZERO)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE,clearCookie.toString());
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/csrf")
    public ResponseEntity<Map<String ,String>> getCsrfToken(CsrfToken csrfToken){
        return ResponseEntity.ok(Map.of("token",csrfToken.getToken()));
    }
    @PostMapping("/logout-all")
    public ResponseEntity<Void> logOutALl(Authentication authentication,HttpServletResponse httpResponse){
        UserPrincipal principal=(UserPrincipal) authentication.getPrincipal();
        authService.logOutAll(principal.getUser().getUserId());
        ResponseCookie clearCookie=ResponseCookie.from("refresh_token","")
                .httpOnly(true)
                .secure(false)
                .sameSite("lax")
                .path("/api/v1/auth")
                .maxAge(Duration.ZERO)
                .build();
        httpResponse.addHeader(HttpHeaders.SET_COOKIE,clearCookie.toString());
        return ResponseEntity.noContent().build();
    }
}
