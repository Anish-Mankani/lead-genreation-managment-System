package com.lgms.leadmanagementsystem.lead.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AgentPerformance {
    private Long userId;
    private String userName;
    private int totalAssigned;
    private int contacted;
    private int qualified;
    private int converted;
    private int rejected;
}