package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.users.config.JwtProperties;
import com.umesh.eventbooking.users.entity.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
@Service
public class JwtService {
    private final JwtProperties jwtProperties;
    public JwtService (JwtProperties jwtProperties){
        this.jwtProperties=jwtProperties;
    }
    private SecretKey getSigningKey(){
        byte[] keyBytes= Decoders.BASE64.decode(jwtProperties.secret());
        return Keys.hmacShaKeyFor(keyBytes);
    }
    public String generateAccessToken(Authentication authentication){
        UserPrincipal userPrincipal=(UserPrincipal)authentication.getPrincipal();
        Instant now =Instant.now();
        List<String> roles=authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        return Jwts.builder().
                subject(userPrincipal.getUser().getUserId().toString())
                .claim("roles",roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(jwtProperties.accessTokenExpirationMs())))
                .signWith(getSigningKey(),Jwts.SIG.HS256)
                .compact();
    }
    private Claims extractAllClaims(String token){
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public Long extractUserId(String token){
        String subject=extractAllClaims(token).getSubject();
        return Long.valueOf(subject);
    }
    public boolean isTokenValid(String token,Long expectedUserId){
        try{
            Claims claim=extractAllClaims(token);
            return claim.getSubject().equals(expectedUserId.toString());
        }catch (JwtException | IllegalArgumentException ex){
            return false;
        }
    }
}
