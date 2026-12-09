package com.project1.ExpenseTracker.service;

import com.project1.ExpenseTracker.dto.LoginResponse;
import com.project1.ExpenseTracker.entity.*;
import com.project1.ExpenseTracker.repository.RefreshSessions;
import com.project1.ExpenseTracker.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.BadCredentialsException;
import java.time.*;
import java.security.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

@Service
public class SessionService {
    private final RefreshSessions sessions;
    private final JwtService jwt;
    private final SecureRandom random = new SecureRandom();
    public SessionService(RefreshSessions sessions, JwtService jwt) {
        this.sessions = sessions;
        this.jwt = jwt;
    }
    private String digest(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    @Transactional
    public LoginResponse issue(User user, Instant expiry) {
        sessions.purgeExpired(Instant.now());
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.save(new RefreshSession(digest(raw), user, expiry));
        LoginResponse response = new LoginResponse(jwt.generateToken(user.getUsername()));
        response.setRefreshToken(raw);
        return response;
    }
    @Transactional
    public LoginResponse rotate(String raw) {
        String key = digest(raw);
        RefreshSession session = sessions.findById(key)
                .orElseThrow(() -> new BadCredentialsException("Session expired"));
        if (!session.expiresAt().isAfter(Instant.now()) || sessions.consume(key) != 1)
            throw new BadCredentialsException("Session expired");
        return issue(session.account(), session.expiresAt());
    }
    @Transactional
    public void revoke(String raw) { sessions.consume(digest(raw)); }
}
