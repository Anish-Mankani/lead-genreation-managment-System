package com.lgms.leadmanagementsystem.lead.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeadActivityLog {
    private Long id;
    private Long leadId;
    private Long userId;
    private String action;
    private String notes;
    private LocalDateTime timestamp;
}