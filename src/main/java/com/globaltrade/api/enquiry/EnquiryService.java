// Copyright (c) 2026 Viaan Global Trade. All rights reserved.
package com.globaltrade.api.enquiry;

import com.globaltrade.api.enquiry.EnquiryDtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EnquiryService {

    private final EnquiryRepository repository;

    public EnquiryService(EnquiryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Enquiry create(EnquiryRequest r) {
        Enquiry e = new Enquiry();
        e.setName(clean(r.name()));
        e.setCompany(clean(r.company()));
        e.setEmail(clean(r.email()).toLowerCase());
        e.setPhone(clean(r.phone()));
        e.setCountry(clean(r.country()));
        e.setIpAddress(clean(r.ipAddress()));
        e.setEnquiryType(clean(r.enquiryType()));
        e.setProduct(clean(r.product()));
        e.setQuantity(clean(r.quantity()));
        e.setUnit(clean(r.unit()));
        e.setDestinationPort(clean(r.destinationPort()));
        e.setIncoterm(clean(r.incoterm()));
        e.setMessage(clean(r.message()));
        return repository.save(e);
    }

    @Transactional(readOnly = true)
    public PageResponse<EnquiryResponse> list(EnquiryStatus status, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Enquiry> result = status == null
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
        return new PageResponse<>(
                result.getContent().stream().map(EnquiryResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public EnquiryResponse get(Long id) {
        return EnquiryResponse.from(find(id));
    }

    @Transactional
    public EnquiryResponse updateStatus(Long id, StatusUpdate update) {
        Enquiry e = find(id);
        e.setStatus(update.status());
        if (update.adminNotes() != null) {
            e.setAdminNotes(update.adminNotes().trim());
        }
        return EnquiryResponse.from(e);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    @Transactional(readOnly = true)
    public Stats stats() {
        return new Stats(
                repository.count(),
                repository.countByStatus(EnquiryStatus.NEW),
                repository.countByStatus(EnquiryStatus.CONTACTED),
                repository.countByStatus(EnquiryStatus.QUOTED),
                repository.countByStatus(EnquiryStatus.WON),
                repository.countByStatus(EnquiryStatus.CLOSED));
    }

    private Enquiry find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enquiry " + id + " not found"));
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
