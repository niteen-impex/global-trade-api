// Copyright (c) 2026 Viaan Global Trade. All rights reserved.
package com.globaltrade.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Authenticates admin sessions created using the configured ADMIN_API_KEY.
 */
@Component
public class AdminKeyGuard {

    public static final String LOGIN_HEADER = "X-Admin-Key";
    public static final String HEADER = "X-Admin-Session";
    private static final long SESSION_TIMEOUT_NANOS = Duration.ofMinutes(15).toNanos();
    private static final SecureRandom RANDOM = new SecureRandom();

    private final byte[] expected;
    private final ConcurrentMap<String, Session> sessions = new ConcurrentHashMap<>();

    public AdminKeyGuard(@Value("${app.admin-api-key:}") String adminKey) {
        this.expected = adminKey.getBytes(StandardCharsets.UTF_8);
    }

    public void check(String providedKey) {
        requireConfigured();
        Session session = providedKey == null ? null : sessions.get(providedKey);
        if (session == null) {
            throw invalidSession();
        }

        synchronized (session) {
            long now = System.nanoTime();
            if (now - session.lastActivityNanos >= SESSION_TIMEOUT_NANOS) {
                sessions.remove(providedKey, session);
                throw invalidSession();
            }
            session.lastActivityNanos = now;
        }
    }

    public String createSession(String providedKey) {
        requireConfigured();
        byte[] provided = providedKey == null ? new byte[0] : providedKey.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, provided)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid admin key");
        }

        long now = System.nanoTime();
        sessions.entrySet().removeIf(entry -> now - entry.getValue().lastActivityNanos >= SESSION_TIMEOUT_NANOS);
        byte[] tokenBytes = new byte[32];
        RANDOM.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        sessions.put(token, new Session(now));
        return token;
    }

    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    private void requireConfigured() {
        if (expected.length == 0) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Admin API key is not configured");
        }
    }

    private static ResponseStatusException invalidSession() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin session is invalid or expired");
    }

    private static final class Session {
        private volatile long lastActivityNanos;

        private Session(long lastActivityNanos) {
            this.lastActivityNanos = lastActivityNanos;
        }
    }
}
