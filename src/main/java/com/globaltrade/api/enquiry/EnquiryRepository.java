// Copyright (c) 2026 Viaan Global Trade. All rights reserved.
package com.globaltrade.api.enquiry;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    Page<Enquiry> findByStatus(EnquiryStatus status, Pageable pageable);

    long countByStatus(EnquiryStatus status);
}
