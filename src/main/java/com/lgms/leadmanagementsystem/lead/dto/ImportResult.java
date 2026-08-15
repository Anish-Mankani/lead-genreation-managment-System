package com.lgms.leadmanagementsystem.lead.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportResult {
    private int totalRows;
    private int successCount;
    private int errorCount;
    private List<String> errors;
}