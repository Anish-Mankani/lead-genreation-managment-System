package com.lgms.leadmanagementsystem.lead.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStats {
    private int totalLeads;
    private Map<String, Integer> byStatus;
    private Map<String, Integer> byCategory;
    private Map<String, Integer> byCountry;
    private Map<String, Integer> bySource;
}