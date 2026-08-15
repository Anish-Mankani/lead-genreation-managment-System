package com.lgms.leadmanagementsystem.lead.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.lgms.leadmanagementsystem.lead.dto.AgentPerformance;
import com.lgms.leadmanagementsystem.lead.dto.DashboardStats;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class ReportService {

    private final LeadService leadService;

    public void exportAgentPerformancePdf(OutputStream outputStream) throws IOException {
        List<AgentPerformance> report = leadService.getAgentPerformanceReport();

        PdfDocument pdf = new PdfDocument(new PdfWriter(outputStream));
        Document document = new Document(pdf);

        document.add(new Paragraph("Agent Performance Report").setBold().setFontSize(18));
        document.add(new Paragraph(" "));

        Table table = new Table(6);
        table.addHeaderCell(new Cell().add(new Paragraph("Agent")));
        table.addHeaderCell(new Cell().add(new Paragraph("Assigned")));
        table.addHeaderCell(new Cell().add(new Paragraph("Contacted")));
        table.addHeaderCell(new Cell().add(new Paragraph("Qualified")));
        table.addHeaderCell(new Cell().add(new Paragraph("Converted")));
        table.addHeaderCell(new Cell().add(new Paragraph("Rejected")));

        for (AgentPerformance ap : report) {
            table.addCell(ap.getUserName());
            table.addCell(String.valueOf(ap.getTotalAssigned()));
            table.addCell(String.valueOf(ap.getContacted()));
            table.addCell(String.valueOf(ap.getQualified()));
            table.addCell(String.valueOf(ap.getConverted()));
            table.addCell(String.valueOf(ap.getRejected()));
        }

        document.add(table);
        document.close();
    }

    public void exportAgentPerformanceExcel(OutputStream outputStream) throws IOException {
        List<AgentPerformance> report = leadService.getAgentPerformanceReport();

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Agent Performance");

            Row header = sheet.createRow(0);
            String[] headers = {"Agent", "Assigned", "Contacted", "Qualified", "Converted", "Rejected"};
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }

            int rowIdx = 1;
            for (AgentPerformance ap : report) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(ap.getUserName());
                row.createCell(1).setCellValue(ap.getTotalAssigned());
                row.createCell(2).setCellValue(ap.getContacted());
                row.createCell(3).setCellValue(ap.getQualified());
                row.createCell(4).setCellValue(ap.getConverted());
                row.createCell(5).setCellValue(ap.getRejected());
            }

            workbook.write(outputStream);
        }
    }

    public void exportDashboardStatsPdf(OutputStream outputStream) throws IOException {
        DashboardStats stats = leadService.getDashboardStats();

        PdfDocument pdf = new PdfDocument(new PdfWriter(outputStream));
        Document document = new Document(pdf);

        document.add(new Paragraph("Dashboard Report").setBold().setFontSize(18));
        document.add(new Paragraph("Total Leads: " + stats.getTotalLeads()));
        document.add(new Paragraph(" "));

        addStatSection(document, "By Status", stats.getByStatus());
        addStatSection(document, "By Category", stats.getByCategory());
        addStatSection(document, "By Country", stats.getByCountry());
        addStatSection(document, "By Source", stats.getBySource());

        document.close();
    }

    private void addStatSection(Document document, String title, Map<String, Integer> data) {
        document.add(new Paragraph(title).setBold().setFontSize(14));
        Table table = new Table(2);
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            table.addCell(entry.getKey());
            table.addCell(String.valueOf(entry.getValue()));
        }
        document.add(table);
        document.add(new Paragraph(" "));
    }
}