package com.umesh.eventbooking.users.service;

import com.umesh.eventbooking.users.config.RefreshTokenProperties;
import com.umesh.eventbooking.users.dto.RefreshTokenResult;
import com.umesh.eventbooking.users.entity.RefreshToken;
import com.umesh.eventbooking.users.entity.User;
import com.umesh.eventbooking.users.repository.RefreshTokenRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

public class RefreshTokenService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final RefreshTokenProperties refreshTokenProperties;
    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenProperties properties, RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenProperties = properties;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public RefreshTokenResult createRefreshToken(User user, String userAgent) {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        String tokenHash = hashToken(rawToken);
        Instant expiresAt=Instant.now().plusSeconds(refreshTokenProperties.expirationDays()*24*60*60);
        UUID familyId=UUID.randomUUID();
        RefreshToken refreshToken=new RefreshToken(user,tokenHash,familyId,expiresAt,userAgent);
        refreshTokenRepository.save(refreshToken);
        return new RefreshTokenResult(rawToken,expiresAt);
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
}

