// Copyright (c) 2026 Viaan Global Trade. All rights reserved.
package com.globaltrade.api.enquiry;

import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

/** Request / response shapes used by the REST API. */
public final class EnquiryDtos {

    private EnquiryDtos() {}

    /** What the website's enquiry form sends. */
    public record EnquiryRequest(
            @NotBlank @Size(min = 2, max = 120) String name,
            @Size(max = 160) String company,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Pattern(regexp = "^[+\\d\\s()-]{7,20}$", message = "must be a valid phone number") String phone,
            @NotBlank @Size(max = 80) String country,
            @Size(max = 45) String ipAddress,
            @Size(max = 60) String enquiryType,
            @NotBlank @Size(max = 160) String product,
            @Size(max = 40) String quantity,
            @Size(max = 40) String unit,
            @Size(max = 160) String destinationPort,
            @Size(max = 20) String incoterm,
            @NotBlank @Size(min = 10, max = 5000) String message,
            /** Honeypot field: real users leave it empty. */
            String botcheck
    ) {}

    public record EnquiryCreated(Long id, String message) {}

    public record EnquiryResponse(
            Long id, String name, String company, String email, String phone, String country,
            String ipAddress, String enquiryType, String product, String quantity, String unit, String destinationPort,
            String incoterm, String message, EnquiryStatus status, String adminNotes,
            Instant createdAt, Instant updatedAt
    ) {
        static EnquiryResponse from(Enquiry e) {
            return new EnquiryResponse(
                    e.getId(), e.getName(), e.getCompany(), e.getEmail(), e.getPhone(), e.getCountry(),
                    e.getIpAddress(), e.getEnquiryType(), e.getProduct(), e.getQuantity(), e.getUnit(), e.getDestinationPort(),
                    e.getIncoterm(), e.getMessage(), e.getStatus(), e.getAdminNotes(),
                    e.getCreatedAt(), e.getUpdatedAt());
        }
    }

    public record StatusUpdate(@NotNull EnquiryStatus status, @Size(max = 2000) String adminNotes) {}

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}

    public record Stats(long total, long newCount, long contacted, long quoted, long won, long closed) {}
}
