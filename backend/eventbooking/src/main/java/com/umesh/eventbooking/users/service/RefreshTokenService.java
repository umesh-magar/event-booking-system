package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.common.exception.InvalidTokenException;
import com.umesh.eventbooking.common.exception.RefreshTokenReuseException;
import com.umesh.eventbooking.users.config.RefreshTokenProperties;
import com.umesh.eventbooking.users.dto.RefreshTokenResult;
import com.umesh.eventbooking.users.entity.RefreshToken;
import com.umesh.eventbooking.users.entity.User;
import com.umesh.eventbooking.users.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

@Service
public class RefreshTokenService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final RefreshTokenProperties refreshTokenProperties;
    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenProperties properties, RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenProperties = properties;
        this.refreshTokenRepository = refreshTokenRepository;
    }
@Transactional
    public RefreshTokenResult createRefreshToken(User user, String userAgent) {
     UUID familyId=UUID.randomUUID();
        return createTokenForFamily(user, userAgent,familyId);
    }
    @Transactional(rollbackFor = RefreshTokenReuseException.class)
    public RefreshTokenResult rotateRefreshToken(String rawToken,String useAgent){
        if(rawToken==null && rawToken.isBlank()){
            throw  new InvalidTokenException("refresh token required");
        }
        String tokenHash=hashToken(rawToken);
         RefreshToken currentToken=refreshTokenRepository.findByTokenHash(tokenHash).orElseThrow(()->
                 new InvalidTokenException("Invalid refreshToken"));
         if(currentToken.isRevoked()){
             revokeFamily(currentToken.getFamilyId());
             throw new RefreshTokenReuseException("refresh token reuse detected. Please log in");
         }
         if(currentToken.isExpired()){
             throw  new InvalidTokenException("refresh token expired");
         }
         User user=currentToken.getUser();
         if(!user.getEnabled()){
             throw new InvalidTokenException("User account is disabled");
         }
         currentToken.revoke();
         return createTokenForFamily(user,useAgent,currentToken.getFamilyId());
    }
    private void revokeFamily(UUID familyId){
        refreshTokenRepository.findAllByFamilyId(familyId).forEach(RefreshToken::revoke);
    }
    private RefreshTokenResult createTokenForFamily(User user, String userAgent, UUID familyId){
     byte[] randomBytes=new byte[32];
     SECURE_RANDOM.nextBytes(randomBytes);
     String rawToken=Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
     String tokenHash=hashToken(rawToken);
     Instant expiresAt=Instant.now().plusSeconds(refreshTokenProperties.expirationDays()*24*60*60);
     RefreshToken refreshToken=new RefreshToken(user,tokenHash,familyId,expiresAt,userAgent);
     refreshTokenRepository.save(refreshToken);
     return new RefreshTokenResult(user.getUserId(),rawToken,expiresAt);
    }
    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA_256 algorithm is unavailable", ex);
        }
    }
    @Transactional
    public void revokeRefreshToken(String rawToken){
        if(rawToken==null || rawToken.isBlank()) {
            return;
        }
        String tokenHash=hashToken(rawToken);
        Optional<RefreshToken> tokenOptional=refreshTokenRepository.findByTokenHash(tokenHash);
        tokenOptional.ifPresent(token->revokeFamily(token.getFamilyId()));
    }
    @Transactional
public void revokeAllUsersToken(Long userId){
    List<RefreshToken> tokens=refreshTokenRepository.findAllByUserId(userId);
    tokens.forEach(RefreshToken::revoke);
}
}

