package com.lgms.leadmanagementsystem.lead.controller;

import com.lgms.leadmanagementsystem.lead.dto.FileHeaders;
import com.lgms.leadmanagementsystem.lead.dto.ImportResult;
import com.lgms.leadmanagementsystem.lead.model.Lead;
import com.lgms.leadmanagementsystem.lead.model.LeadActivityLog;
import com.lgms.leadmanagementsystem.lead.service.LeadImportService;
import com.lgms.leadmanagementsystem.lead.service.LeadService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leads")
@AllArgsConstructor
public class LeadController {

    private final LeadService leadService;
    private final LeadImportService leadImportService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public ResponseEntity<Lead> create(@Valid @RequestBody Lead lead) {
        return ResponseEntity.ok(leadService.create(lead));
    }

    @GetMapping
    public ResponseEntity<List<Lead>> getAll() {
        return ResponseEntity.ok(leadService.getVisibleLeads());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lead> getById(@PathVariable Long id) {
        return ResponseEntity.ok(leadService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public ResponseEntity<Lead> update(@PathVariable Long id, @Valid @RequestBody Lead lead) {
        return ResponseEntity.ok(leadService.update(id, lead));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        leadService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public ResponseEntity<Lead> changeStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Lead.Status newStatus = Lead.Status.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(leadService.changeStatus(id, newStatus));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Lead> assignTo(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(leadService.assignTo(id, body.get("userId")));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Lead>> search(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long countryId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Lead.Status status,
            @RequestParam(required = false) Lead.Source source,
            @RequestParam(required = false) Long assignedTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) String search
    ) {
        LocalDateTime from = dateFrom != null ? dateFrom.atStartOfDay() : null;
        LocalDateTime to = dateTo != null ? dateTo.atTime(23, 59, 59) : null;

        return ResponseEntity.ok(leadService.searchVisible(categoryId, countryId, city, status, source, assignedTo, from, to, search));
    }

    @GetMapping("/check-duplicates")
    public ResponseEntity<List<Lead>> checkDuplicates(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String businessName,
            @RequestParam(required = false) String city
    ) {
        return ResponseEntity.ok(leadService.checkDuplicates(phone, email, businessName, city));
    }
    @GetMapping("/{id}/activity")
    public ResponseEntity<List<LeadActivityLog>> getActivity(@PathVariable Long id) {
        return ResponseEntity.ok(leadService.getActivityLog(id));
    }

    @PatchMapping("/bulk-assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<Lead>> assignBulk(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Integer> rawIds = (List<Integer>) body.get("leadIds");
        List<Long> leadIds = rawIds.stream().map(Integer::longValue).toList();
        Long userId = ((Number) body.get("userId")).longValue();

        return ResponseEntity.ok(leadService.assignBulk(leadIds, userId));
    }

    @PatchMapping("/bulk-assign-by-filter")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<Lead>> assignBulkByFilter(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long countryId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Lead.Status status,
            @RequestParam(required = false) Lead.Source source,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) String search,
            @RequestBody Map<String, Long> body
    ) {
        LocalDateTime from = dateFrom != null ? dateFrom.atStartOfDay() : null;
        LocalDateTime to = dateTo != null ? dateTo.atTime(23, 59, 59) : null;
        Long userId = body.get("userId");

        return ResponseEntity.ok(leadService.assignBulkByFilter(categoryId, countryId, city, status, source, from, to, search, userId));
    }

    @PostMapping("/import")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ImportResult> importFile(@RequestParam("file") MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"))) {
            return ResponseEntity.ok(leadImportService.importExcel(file));
        }
        return ResponseEntity.ok(leadImportService.importCsv(file));
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<Void> addNote(@PathVariable Long id, @RequestBody Map<String, String> body) {
        leadService.addNote(id, body.get("note"));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/assign-multiple")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Lead> assignMultiple(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        return ResponseEntity.ok(leadService.assignMultiple(id, body.get("userIds")));
    }

    @GetMapping("/{id}/assignees")
    public ResponseEntity<List<Long>> getAssignees(@PathVariable Long id) {
        return ResponseEntity.ok(leadService.getAssignedUsers(id));
    }

    @DeleteMapping("/{id}/assign/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> unassign(@PathVariable Long id, @PathVariable Long userId) {
        leadService.unassignUser(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<Lead>> getMyLeads() {
        return ResponseEntity.ok(leadService.getMyLeads());
    }

    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void exportFile(
            HttpServletResponse response,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long countryId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Lead.Status status,
            @RequestParam(required = false) Lead.Source source,
            @RequestParam(required = false) Long assignedTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "csv") String format
    ) throws IOException {
        LocalDateTime from = dateFrom != null ? dateFrom.atStartOfDay() : null;
        LocalDateTime to = dateTo != null ? dateTo.atTime(23, 59, 59) : null;

        if ("xlsx".equalsIgnoreCase(format)) {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=leads_export.xlsx");
            leadImportService.exportExcel(response.getOutputStream(), categoryId, countryId, city, status, source, assignedTo, from, to, search);
        } else {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition", "attachment; filename=leads_export.csv");
            leadImportService.exportCsv(response.getWriter(), categoryId, countryId, city, status, source, assignedTo, from, to, search);
        }
    }
    @PostMapping("/import/preview")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<FileHeaders> previewImport(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(leadImportService.previewHeaders(file));
    }

    @PostMapping("/import/mapped")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ImportResult> importMapped(
            @RequestParam("file") MultipartFile file,
            @RequestParam("mapping") String mappingJson
    ) throws com.fasterxml.jackson.core.JsonProcessingException {
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        Map<String, Integer> mapping = mapper.readValue(mappingJson, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Integer>>() {});
        return ResponseEntity.ok(leadImportService.importMapped(file, mapping));
    }
}