package com.lgms.leadmanagementsystem.lead.service;

import com.lgms.leadmanagementsystem.lead.dao.CategoryDao;
import com.lgms.leadmanagementsystem.lead.dao.CountryDao;
import com.lgms.leadmanagementsystem.lead.dto.FileHeaders;
import com.lgms.leadmanagementsystem.lead.dto.ImportResult;
import com.lgms.leadmanagementsystem.lead.model.Category;
import com.lgms.leadmanagementsystem.lead.model.Country;
import com.lgms.leadmanagementsystem.lead.model.Lead;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import lombok.AllArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class LeadImportService {

    private final LeadService leadService;
    private final CategoryDao categoryDao;
    private final CountryDao countryDao;
    private final CacheManager cacheManager;



    public ImportResult importCsv(MultipartFile file) {
        List<String> errors = new ArrayList<>();
        int total = 0;
        int success = 0;

        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] header = reader.readNext(); // skip header row
            String[] row;
            int rowNum = 1;

            while ((row = reader.readNext()) != null) {
                rowNum++;
                total++;
                try {
                    Lead lead = mapRowToLead(row);
                    leadService.create(lead);
                    success++;
                } catch (Exception e) {
                    errors.add("Row " + rowNum + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            errors.add("Failed to read file: " + e.getMessage());
        }
        Cache categoryCache = cacheManager.getCache("categories");
        if (categoryCache != null) {
            categoryCache.clear();
        }

        Cache countryCache = cacheManager.getCache("countries");
        if (countryCache != null) {
            countryCache.clear();
        }

        return new ImportResult(total, success, total - success, errors);
    }

    private Lead mapRowToLead(String[] row) {
        String businessName = row[0].trim();
        String categoryName = row[1].trim();
        String countryName = row[2].trim();
        String city = row.length > 3 ? row[3].trim() : null;
        String address = row.length > 4 ? row[4].trim() : null;
        String phone = row.length > 5 ? row[5].trim() : null;
        String email = row.length > 6 ? row[6].trim() : null;
        String website = row.length > 7 ? row[7].trim() : null;
        String sourceStr = row.length > 8 ? row[8].trim() : "IMPORT";

        return assembleLead(businessName, categoryName, countryName, city, address, phone, email, website, sourceStr);
    }

    public ImportResult importExcel(MultipartFile file) {
        List<String> errors = new ArrayList<>();
        int total = 0;
        int success = 0;
        String lastBusinessName = null;

        try (org.apache.poi.ss.usermodel.Workbook workbook =
                     new org.apache.poi.xssf.usermodel.XSSFWorkbook(file.getInputStream())) {

            org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(0);
            org.apache.poi.ss.usermodel.Row headerRow = sheet.getRow(0);

            Map<String, Integer> colIndex = new HashMap<>();
            for (org.apache.poi.ss.usermodel.Cell cell : headerRow) {
                String header = cellToString(headerRow, cell.getColumnIndex());
                if (header != null) {
                    colIndex.put(header.trim().toLowerCase().replace(" ", ""), cell.getColumnIndex());
                }
            }

            int rowNum = 0;
            for (org.apache.poi.ss.usermodel.Row row : sheet) {
                if (rowNum == 0) { rowNum++; continue; }
                rowNum++;
                total++;
                try {
                    String currentName = cellByName(row, colIndex, "businessname");
                    if (currentName == null || currentName.isBlank()) {
                        currentName = lastBusinessName; // fill down from merged cell above
                    } else {
                        lastBusinessName = currentName;
                    }

                    Lead lead = mapExcelRowToLead(row, colIndex, currentName);
                    leadService.create(lead);
                    success++;
                } catch (Exception e) {
                    errors.add("Row " + rowNum + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            errors.add("Failed to read file: " + e.getMessage());
        }

        return new ImportResult(total, success, total - success, errors);
    }

    private Lead mapExcelRowToLead(org.apache.poi.ss.usermodel.Row row, Map<String, Integer> colIndex, String businessName) {
        String categoryName = cellByName(row, colIndex, "categoryname");
        String countryName = cellByName(row, colIndex, "countryname");
        String city = cellByName(row, colIndex, "city");
        String address = cellByName(row, colIndex, "address");
        String phone = cellByName(row, colIndex, "phone");
        String email = cellByName(row, colIndex, "email");
        String website = cellByName(row, colIndex, "website");
        String sourceStr = cellByName(row, colIndex, "source");

        return assembleLead(businessName, categoryName, countryName, city, address, phone, email, website, sourceStr);
    }

    private String cellByName(org.apache.poi.ss.usermodel.Row row, Map<String, Integer> colIndex, String key) {
        Integer idx = colIndex.get(key);
        if (idx == null) return null;
        return cellToString(row, idx);
    }

    // ---------------------------------------------------------------
    // NEW: field-mapping import — person picks which column = which field
    // ---------------------------------------------------------------

    /**
     * Reads just the header row + first data row so the frontend can show
     * a "map your columns" screen before committing to a full import.
     */
    public FileHeaders previewHeaders(MultipartFile file) {
        String filename = file.getOriginalFilename();
        boolean isExcel = filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"));

        try {
            if (isExcel) {
                try (org.apache.poi.ss.usermodel.Workbook workbook =
                             new org.apache.poi.xssf.usermodel.XSSFWorkbook(file.getInputStream())) {
                    org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(0);
                    org.apache.poi.ss.usermodel.Row headerRow = sheet.getRow(0);
                    org.apache.poi.ss.usermodel.Row sampleRow = sheet.getRow(1);

                    List<String> headers = new ArrayList<>();
                    List<String> sample = new ArrayList<>();
                    int colCount = headerRow.getLastCellNum();
                    for (int i = 0; i < colCount; i++) {
                        headers.add(nullSafeText(cellToString(headerRow, i)));
                        sample.add(sampleRow != null ? nullSafeText(cellToString(sampleRow, i)) : "");
                    }
                    return new FileHeaders(headers, sample);
                }
            } else {
                try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
                    String[] header = reader.readNext();
                    String[] sample = reader.readNext();
                    List<String> headers = header != null ? new ArrayList<>(Arrays.asList(header)) : new ArrayList<>();
                    List<String> sampleList = sample != null ? new ArrayList<>(Arrays.asList(sample)) : new ArrayList<>();
                    return new FileHeaders(headers, sampleList);
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Could not read file: " + e.getMessage());
        }
    }

    /**
     * Imports using an explicit column mapping supplied by the person,
     * e.g. {"businessName": 2, "categoryName": 0, "phone": 5, ...}
     * Values are column indexes (0-based) in the uploaded file.
     */
    public ImportResult importMapped(MultipartFile file, Map<String, Integer> mapping) {
        String filename = file.getOriginalFilename();
        boolean isExcel = filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"));

        List<String> errors = new ArrayList<>();
        int total = 0;
        int success = 0;

        try {
            if (isExcel) {
                try (org.apache.poi.ss.usermodel.Workbook workbook =
                             new org.apache.poi.xssf.usermodel.XSSFWorkbook(file.getInputStream())) {
                    org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(0);
                    int rowNum = 0;
                    for (org.apache.poi.ss.usermodel.Row row : sheet) {
                        if (rowNum == 0) { rowNum++; continue; }
                        rowNum++;
                        total++;
                        try {
                            Lead lead = buildLeadFromExcelRow(row, mapping);
                            leadService.create(lead);
                            success++;
                        } catch (Exception e) {
                            errors.add("Row " + rowNum + ": " + e.getMessage());
                        }
                    }
                }
            } else {
                try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
                    reader.readNext(); // skip header
                    String[] row;
                    int rowNum = 1;
                    while ((row = reader.readNext()) != null) {
                        rowNum++;
                        total++;
                        try {
                            Lead lead = buildLeadFromCsvRow(row, mapping);
                            leadService.create(lead);
                            success++;
                        } catch (Exception e) {
                            errors.add("Row " + rowNum + ": " + e.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            errors.add("Failed to read file: " + e.getMessage());
        }

        return new ImportResult(total, success, total - success, errors);
    }

    private String getMapped(Map<String, Integer> mapping, String field, String[] row) {
        Integer idx = mapping.get(field);
        if (idx == null || idx < 0 || idx >= row.length) return null;
        String val = row[idx];
        return val == null ? null : val.trim();
    }

    private String getMapped(Map<String, Integer> mapping, String field, org.apache.poi.ss.usermodel.Row row) {
        Integer idx = mapping.get(field);
        if (idx == null || idx < 0) return null;
        return cellToString(row, idx);
    }

    private Lead buildLeadFromCsvRow(String[] row, Map<String, Integer> mapping) {
        String businessName = getMapped(mapping, "businessName", row);
        String categoryName = getMapped(mapping, "categoryName", row);
        String countryName = getMapped(mapping, "countryName", row);
        String city = getMapped(mapping, "city", row);
        String address = getMapped(mapping, "address", row);
        String phone = getMapped(mapping, "phone", row);
        String email = getMapped(mapping, "email", row);
        String website = getMapped(mapping, "website", row);
        String sourceStr = getMapped(mapping, "source", row);
        return assembleLead(businessName, categoryName, countryName, city, address, phone, email, website, sourceStr);
    }

    private Lead buildLeadFromExcelRow(org.apache.poi.ss.usermodel.Row row, Map<String, Integer> mapping) {
        String businessName = getMapped(mapping, "businessName", row);
        String categoryName = getMapped(mapping, "categoryName", row);
        String countryName = getMapped(mapping, "countryName", row);
        String city = getMapped(mapping, "city", row);
        String address = getMapped(mapping, "address", row);
        String phone = getMapped(mapping, "phone", row);
        String email = getMapped(mapping, "email", row);
        String website = getMapped(mapping, "website", row);
        String sourceStr = getMapped(mapping, "source", row);
        return assembleLead(businessName, categoryName, countryName, city, address, phone, email, website, sourceStr);
    }

    // ---------------------------------------------------------------
    // Shared lead-building + category/country auto-create logic
    // ---------------------------------------------------------------

    private Lead assembleLead(String businessName, String categoryName, String countryName, String city,
                              String address, String phone, String email, String website, String sourceStr) {
        if (businessName == null || businessName.isBlank()) {
            throw new IllegalArgumentException("Business name is required");
        }

        Category category = findOrCreateCategory(categoryName);
        Country country = findOrCreateCountry(countryName);

        Lead lead = new Lead();
        lead.setBusinessName(businessName);
        lead.setCategoryId(category.getId());
        lead.setCountryId(country.getId());
        lead.setCity(city);
        lead.setAddress(address);
        lead.setPhone(phone);
        lead.setEmail(email);
        lead.setWebsite(website);
        lead.setSource(parseSource(sourceStr));
        lead.setCreatedAt(LocalDateTime.now());
        lead.setUpdatedAt(LocalDateTime.now());

        return lead;
    }

    private Category findOrCreateCategory(String name) {
        String safeName = (name == null || name.isBlank()) ? "Uncategorized" : name;
        return categoryDao.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(safeName))
                .findFirst()
                .orElseGet(() -> categoryDao.save(new Category(null, safeName)));
    }

    private Country findOrCreateCountry(String name) {
        String safeName = (name == null || name.isBlank()) ? "Unknown" : name;
        return countryDao.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(safeName))
                .findFirst()
                .orElseGet(() -> {
                    String code = generateUniqueCountryCode(safeName);
                    return countryDao.save(new Country(null, safeName, code));
                });
    }

    private String generateUniqueCountryCode(String name) {
        List<Country> existing = countryDao.findAll();

        // Try initials of each word first (e.g. "United States" -> "US", "United Arab Emirates" -> "UAE")
        String[] words = name.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) initials.append(Character.toUpperCase(w.charAt(0)));
        }
        String candidate = initials.length() >= 2
                ? initials.substring(0, Math.min(initials.length(), 3))
                : name.substring(0, Math.min(2, name.length())).toUpperCase();

        if (existing.stream().noneMatch(c -> c.getCode().equalsIgnoreCase(candidate))) {
            return candidate;
        }

        // Fallback: first N letters of the name itself
        String base = name.replaceAll("[^A-Za-z]", "").toUpperCase();
        for (int len = 2; len <= Math.min(base.length(), 5); len++) {
            String attempt = base.substring(0, len);
            if (existing.stream().noneMatch(c -> c.getCode().equalsIgnoreCase(attempt))) {
                return attempt;
            }
        }

        // Last resort: append a number until unique
        int suffix = 1;
        String finalCode;
        while (true) {
            finalCode = base.substring(0, Math.min(base.length(), 3)) + suffix;
            String candidateCode = finalCode;
            boolean taken = existing.stream().anyMatch(c -> c.getCode().equalsIgnoreCase(candidateCode));
            if (!taken) break;
            suffix++;
        }
        return finalCode;
    }

    // ---------------------------------------------------------------
    // Export
    // ---------------------------------------------------------------

    public void exportCsv(java.io.Writer writer, Long categoryId, Long countryId, String city,
                          Lead.Status status, Lead.Source source, Long assignedTo,
                          LocalDateTime dateFrom, LocalDateTime dateTo, String searchText) throws java.io.IOException {

        List<Lead> leads = leadService.search(categoryId, countryId, city, status, source, assignedTo, dateFrom, dateTo, searchText);

        CSVWriter csvWriter = new CSVWriter(writer);

        String[] header = {"businessName", "categoryId", "countryId", "city", "address",
                "phone", "email", "website", "linkedinUrl", "mapsUrl", "rating",
                "reviewsCount", "source", "status", "assignedTo", "notes", "tags",
                "createdAt", "updatedAt"};
        csvWriter.writeNext(header);

        for (Lead lead : leads) {
            String[] row = {
                    nullSafe(lead.getBusinessName()),
                    nullSafe(lead.getCategoryId()),
                    nullSafe(lead.getCountryId()),
                    nullSafe(lead.getCity()),
                    nullSafe(lead.getAddress()),
                    nullSafe(lead.getPhone()),
                    nullSafe(lead.getEmail()),
                    nullSafe(lead.getWebsite()),
                    nullSafe(lead.getLinkedinUrl()),
                    nullSafe(lead.getMapsUrl()),
                    nullSafe(lead.getRating()),
                    nullSafe(lead.getReviewsCount()),
                    nullSafe(lead.getSource()),
                    nullSafe(lead.getStatus()),
                    nullSafe(lead.getAssignedTo()),
                    nullSafe(lead.getNotes()),
                    nullSafe(lead.getTags()),
                    nullSafe(lead.getCreatedAt()),
                    nullSafe(lead.getUpdatedAt())
            };
            csvWriter.writeNext(row);
        }

        csvWriter.flush();
    }

    public void exportExcel(java.io.OutputStream outputStream, Long categoryId, Long countryId, String city,
                            Lead.Status status, Lead.Source source, Long assignedTo,
                            LocalDateTime dateFrom, LocalDateTime dateTo, String searchText) throws java.io.IOException {

        List<Lead> leads = leadService.search(categoryId, countryId, city, status, source, assignedTo, dateFrom, dateTo, searchText);

        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("Leads");

            String[] headers = {"businessName", "categoryId", "countryId", "city", "address",
                    "phone", "email", "website", "linkedinUrl", "mapsUrl", "rating",
                    "reviewsCount", "source", "status", "assignedTo", "notes", "tags",
                    "createdAt", "updatedAt"};

            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            int rowIdx = 1;
            for (Lead lead : leads) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(nullSafe(lead.getBusinessName()));
                row.createCell(1).setCellValue(nullSafe(lead.getCategoryId()));
                row.createCell(2).setCellValue(nullSafe(lead.getCountryId()));
                row.createCell(3).setCellValue(nullSafe(lead.getCity()));
                row.createCell(4).setCellValue(nullSafe(lead.getAddress()));
                row.createCell(5).setCellValue(nullSafe(lead.getPhone()));
                row.createCell(6).setCellValue(nullSafe(lead.getEmail()));
                row.createCell(7).setCellValue(nullSafe(lead.getWebsite()));
                row.createCell(8).setCellValue(nullSafe(lead.getLinkedinUrl()));
                row.createCell(9).setCellValue(nullSafe(lead.getMapsUrl()));
                row.createCell(10).setCellValue(nullSafe(lead.getRating()));
                row.createCell(11).setCellValue(nullSafe(lead.getReviewsCount()));
                row.createCell(12).setCellValue(nullSafe(lead.getSource()));
                row.createCell(13).setCellValue(nullSafe(lead.getStatus()));
                row.createCell(14).setCellValue(nullSafe(lead.getAssignedTo()));
                row.createCell(15).setCellValue(nullSafe(lead.getNotes()));
                row.createCell(16).setCellValue(nullSafe(lead.getTags()));
                row.createCell(17).setCellValue(nullSafe(lead.getCreatedAt()));
                row.createCell(18).setCellValue(nullSafe(lead.getUpdatedAt()));
            }

            workbook.write(outputStream);
        }
    }

    // ---------------------------------------------------------------
    // Small shared helpers
    // ---------------------------------------------------------------

    private String cellToString(org.apache.poi.ss.usermodel.Row row, int index) {
        org.apache.poi.ss.usermodel.Cell cell = row.getCell(index);
        if (cell == null) return null;
        cell.setCellType(org.apache.poi.ss.usermodel.CellType.STRING);
        String val = cell.getStringCellValue();
        return val == null ? null : val.trim();
    }

    private Lead.Source parseSource(String raw) {
        if (raw == null || raw.isBlank()) return Lead.Source.IMPORT;
        String normalized = raw.trim().toUpperCase().replace(" ", "_");
        try {
            return Lead.Source.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return Lead.Source.OTHER;
        }
    }

    private String nullSafe(Object value) {
        return value == null ? "" : value.toString();
    }

    private String nullSafeText(String value) {
        return value == null ? "" : value;
    }
}
