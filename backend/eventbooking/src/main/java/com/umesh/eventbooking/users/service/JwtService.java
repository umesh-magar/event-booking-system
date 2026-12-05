package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.users.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

public class JwtService {
    private final JwtProperties jwtProperties;
    public JwtService (JwtProperties jwtProperties){
        this.jwtProperties=jwtProperties;
    }
    private SecretKey getSigningKey(){
        Byte[] keyBytes= Base64.Decoder.decode(jwtProperties.secret());
        return Keys.hmacShaKeyFor(keyBytes);
    }
    public String generateAccessToken(Authentication authentication,Long userId){
        Instant now =Instant.now();
        List<String> roles=authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        return Jwts.builder().
                subject(userId.toString())
                .claim("roles",roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(jwtProperties.accessTokenExpirationMs())))
                .signWith(getSigningKey(),Jwts.SIG.HS256)
                .compact();
    }
}
