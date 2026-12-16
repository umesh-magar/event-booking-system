package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.common.exception.InvalidCredentialsException;
import com.umesh.eventbooking.users.config.JwtProperties;
import com.umesh.eventbooking.users.dto.LoginRequest;
import com.umesh.eventbooking.users.dto.AuthLoginResult;
import com.umesh.eventbooking.users.dto.RefreshTokenResult;
import com.umesh.eventbooking.users.entity.User;
import com.umesh.eventbooking.users.entity.UserPrincipal;
import com.umesh.eventbooking.users.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtProperties jwtProperties;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private  final CustomUserDetailsService userDetailsService;
    private final String tokenType="Bearer";
    public AuthService (AuthenticationManager authenticationManager,JwtProperties jwtProperties,JwtService jwtService,UserRepository userRepository, RefreshTokenService refreshTokenService, CustomUserDetailsService userDetailsService){
        this.authenticationManager=authenticationManager;
        this.jwtProperties=jwtProperties;
        this.jwtService=jwtService;
        this.userRepository=userRepository;
        this.refreshTokenService=refreshTokenService;
        this.userDetailsService=userDetailsService;
    }
    public AuthLoginResult login(LoginRequest request, String userAgent){
        String email=request.email().trim().toLowerCase();
        Authentication authentication;
        try{
             authentication= authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.password()
                    )
            );
        }catch (AuthenticationException exception){
            throw new InvalidCredentialsException("invalid email or password");
        }
        UserPrincipal principal=(UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getUser().getUserId()).orElseThrow(()->new UsernameNotFoundException("user not found"));

        String accessToken= jwtService.generateAccessToken(authentication);
        RefreshTokenResult refreshToken=refreshTokenService.createRefreshToken(user,userAgent);

        long expiresIn=jwtProperties.accessTokenExpirationMs();
        return new AuthLoginResult(
                accessToken,
                refreshToken.rawToken(),
                refreshToken.expiresAt()
        );
    }
    public AuthLoginResult refresh(String rawRefreshToken, String userAgent){
        RefreshTokenResult tokenResult=refreshTokenService.rotateRefreshToken(rawRefreshToken,userAgent);
        UserDetails userDetails=userDetailsService.loadUserById(tokenResult.userId());
        Authentication authentication=new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
        String accessToken= jwtService.generateAccessToken(authentication);
        return  new AuthLoginResult(
                accessToken,
                tokenResult.rawToken(),
                tokenResult.expiresAt()
        );
    }
    @Transactional
    public void logout(String rawRefreshToken){
        refreshTokenService.revokeRefreshToken(rawRefreshToken);
    }
    @Transactional
    public void logOutAll(Long userId){
        refreshTokenService.revokeAllUsersToken(userId);
    }
}
