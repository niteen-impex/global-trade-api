// Copyright (c) 2026 Viaan Global Trade. All rights reserved.
package com.globaltrade.api.enquiry;

import com.globaltrade.api.config.AdminKeyGuard;
import com.globaltrade.api.enquiry.EnquiryDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/enquiries")
public class EnquiryController {

    private final EnquiryService service;
    private final AdminKeyGuard adminGuard;

    public EnquiryController(EnquiryService service, AdminKeyGuard adminGuard) {
        this.service = service;
        this.adminGuard = adminGuard;
    }

    /** PUBLIC — called by the website's Enquiry form. */
    @PostMapping
    public ResponseEntity<EnquiryCreated> create(@Valid @RequestBody EnquiryRequest request) {
        // Honeypot filled → silently accept but do not store (bots get no signal).
        if (request.botcheck() != null && !request.botcheck().isBlank()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(new EnquiryCreated(null, "Thank you"));
        }
        Enquiry saved = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/enquiries/" + saved.getId()))
                .body(new EnquiryCreated(saved.getId(), "Thank you! Your enquiry has been received."));
    }

    // ---------- ADMIN (requires header X-Admin-Key) ----------

    @GetMapping
    public PageResponse<EnquiryResponse> list(
            @RequestHeader(value = AdminKeyGuard.HEADER, required = false) String key,
            @RequestParam(required = false) EnquiryStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        adminGuard.check(key);
        return service.list(status, page, size);
    }

    @GetMapping("/stats")
    public Stats stats(@RequestHeader(value = AdminKeyGuard.HEADER, required = false) String key) {
        adminGuard.check(key);
        return service.stats();
    }

    @GetMapping("/{id}")
    public EnquiryResponse get(@RequestHeader(value = AdminKeyGuard.HEADER, required = false) String key,
                               @PathVariable Long id) {
        adminGuard.check(key);
        return service.get(id);
    }

    @PatchMapping("/{id}/status")
    public EnquiryResponse updateStatus(@RequestHeader(value = AdminKeyGuard.HEADER, required = false) String key,
                                        @PathVariable Long id,
                                        @Valid @RequestBody StatusUpdate update) {
        adminGuard.check(key);
        return service.updateStatus(id, update);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader(value = AdminKeyGuard.HEADER, required = false) String key,
                                       @PathVariable Long id) {
        adminGuard.check(key);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
