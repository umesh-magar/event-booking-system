package com.umesh.eventbooking.users.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_token")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;
    @Column(name="token_hash", nullable = false, unique = true,length = 64,columnDefinition = "CHAR(64)")
    private String tokenHash;
    @Column(name = "family_id", nullable = false)
    private UUID familyId;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "revoked_at")
    private Instant revokedAt;
    @Column(name="user_agent", length = 500)
    private String userAgent;
    @Column(name = "created_at",nullable = false,updatable = false)
    private  Instant createdAt;
    public RefreshToken(User user , String tokenHash, UUID familyId, Instant expiresAt, String userAgent){
        this.user=user;
        this.tokenHash=tokenHash;
        this.familyId=familyId;
        this.expiresAt=expiresAt;
        this.userAgent=userAgent;
    }
    public void revoke(){
        if(this.revokedAt==null){
            revokedAt=Instant.now();
        }
    }
    public boolean isExpired(){
        return !expiresAt.isAfter(Instant.now());
    }
    public boolean isRevoked(){
        return revokedAt!=null;
    }
    public boolean isActive() {
        return !isExpired() && isRevoked();
    }
}
