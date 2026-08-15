package com.lgms.leadmanagementsystem.lead.controller;

import com.lgms.leadmanagementsystem.lead.dto.AgentPerformance;
import com.lgms.leadmanagementsystem.lead.dto.DashboardStats;
import com.lgms.leadmanagementsystem.lead.service.LeadService;
import com.lgms.leadmanagementsystem.lead.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@AllArgsConstructor
public class DashboardController {

    private final LeadService leadService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getStats() {
        return ResponseEntity.ok(leadService.getDashboardStats());
    }
    @GetMapping("/agent-performance")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<AgentPerformance>> getAgentPerformance() {
        return ResponseEntity.ok(leadService.getAgentPerformanceReport());
    }

    private final ReportService reportService;

    @GetMapping("/agent-performance/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void agentPerformancePdf(HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=agent_performance.pdf");
        reportService.exportAgentPerformancePdf(response.getOutputStream());
    }

    @GetMapping("/agent-performance/excel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void agentPerformanceExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=agent_performance.xlsx");
        reportService.exportAgentPerformanceExcel(response.getOutputStream());
    }

    @GetMapping("/stats/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void dashboardStatsPdf(HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=dashboard_report.pdf");
        reportService.exportDashboardStatsPdf(response.getOutputStream());
    }
}