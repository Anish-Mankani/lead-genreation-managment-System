package com.lgms.leadmanagementsystem.lead.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileHeaders {
    private List<String> headers;
    private List<String> sampleRow;
}