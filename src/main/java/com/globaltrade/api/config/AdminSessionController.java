// Copyright (c) 2026 Viaan Global Trade. All rights reserved.
package com.globaltrade.api.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/session")
public class AdminSessionController {

    private final AdminKeyGuard adminGuard;

    public AdminSessionController(AdminKeyGuard adminGuard) {
        this.adminGuard = adminGuard;
    }

    @PostMapping
    public SessionCreated login(
            @RequestHeader(value = AdminKeyGuard.LOGIN_HEADER, required = false) String adminKey) {
        return new SessionCreated(adminGuard.createSession(adminKey), 900);
    }

    @DeleteMapping
    public ResponseEntity<Void> logout(
            @RequestHeader(value = AdminKeyGuard.HEADER, required = false) String sessionToken) {
        adminGuard.logout(sessionToken);
        return ResponseEntity.noContent().build();
    }

    public record SessionCreated(String token, long expiresInSeconds) {}
}
