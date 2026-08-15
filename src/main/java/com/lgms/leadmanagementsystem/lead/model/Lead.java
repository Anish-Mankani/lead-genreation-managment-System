package com.lgms.leadmanagementsystem.lead.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Lead {

    private Long id;

    @NotBlank(message = "Business name is required")
    @Size(min = 2, max = 100, message = "Business name must be between 2-100 characters")
    private String businessName;

    private Long categoryId;
    private Long countryId;
    private String city;
    private String address;

    private String phone;
    private String email;
    private String website;

    private String linkedinUrl;
    private String mapsUrl;

    // General contact person at the business
    private String contactName;
    private String contactPosition;
    private String contactLinkedinUrl;

    // Marketing-specific contact at the business
    private String marketingJobTitle;
    private String marketingEmail;
    private String marketingLinkedinUrl;

    private BigDecimal rating;
    private Integer reviewsCount;

    private Source source;
    private Status status;

    private Long assignedTo;
    private String notes;
    private String tags;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum Source {
        MAPS, LINKEDIN, MANUAL, IMPORT, REFERRAL, API,
        MANUAL_ENTRY, INBOUND_LEAD, TRADE_SHOW, WEB_SCRAPE, PARTNER_DIRECTORY, OTHER
    }

    public enum Status {
        NEW, CONTACTED, QUALIFIED, CONVERTED, REJECTED, DUPLICATE
    }
}