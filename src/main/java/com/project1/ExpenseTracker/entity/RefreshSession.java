package com.project1.ExpenseTracker.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(indexes = @Index(name="refresh_session_expiry", columnList="expires_at"))
public class RefreshSession {
    @Id
    private String digest;
    @ManyToOne(optional = false)
    private User account;
    @Column(name="expires_at", nullable=false)
    private Instant expiresAt;

    protected RefreshSession() {}
    public RefreshSession(String digest, User account, Instant expiresAt) {
        this.digest = digest;
        this.account = account;
        this.expiresAt = expiresAt;
    }
    public User account() { return account; }
    public Instant expiresAt() { return expiresAt; }
}
