package com.tdb.prasadam_backend.controller;


import com.tdb.prasadam.dto.DailyCollectionReportResponse;
import com.tdb.prasadam.service.DailyCollectionReportService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final DailyCollectionReportService reportService;

    public ReportController(
            DailyCollectionReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/daily-collection")
    public ResponseEntity<DailyCollectionReportResponse>
    getDailyCollectionReport(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return ResponseEntity.ok(
                reportService.getDailyReport(date)
        );
    }
}

