
package com.puredrop.dairy.controller;

import com.puredrop.dairy.dto.ReportRequest;
import com.puredrop.dairy.dto.RouteSummaryDto;
import com.puredrop.dairy.service.ReportService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Original Task 1 endpoint
    @GetMapping("/route-summary")
    public List<RouteSummaryDto> getRouteSummary() {

        return reportService.getRouteSummary();
    }

    // Task 2 filtered reporting endpoint
    @GetMapping("/filtered-summary")
    public List<RouteSummaryDto> getFilteredSummary(
            @Valid @ModelAttribute ReportRequest request) {

        return reportService.getFilteredRouteSummary(request);
    }
}
