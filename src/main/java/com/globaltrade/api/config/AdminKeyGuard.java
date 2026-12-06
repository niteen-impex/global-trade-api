package com.globaltrade.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Very small protection for admin endpoints: the caller must send
 * header "X-Admin-Key" equal to the ADMIN_API_KEY environment variable.
 */
@Component
public class AdminKeyGuard {

    public static final String HEADER = "X-Admin-Key";

    private final byte[] expected;

    public AdminKeyGuard(@Value("${app.admin-api-key:}") String adminKey) {
        this.expected = adminKey.getBytes(StandardCharsets.UTF_8);
    }

    public void check(String providedKey) {
        if (expected.length == 0) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Admin API key is not configured");
        }
        byte[] provided = providedKey == null ? new byte[0] : providedKey.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, provided)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid admin key");
        }
    }
}
