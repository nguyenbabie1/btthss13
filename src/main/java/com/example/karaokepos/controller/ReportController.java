package com.example.karaokepos.controller;

import com.example.karaokepos.dto.response.ReportResponse;
import com.example.karaokepos.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/revenue/daily")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ReportResponse daily(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                @RequestParam(required = false) Long branchId) {
        return reportService.revenueByDay(date, branchId);
    }

    @GetMapping("/revenue/branches")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ReportResponse branch(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                 @RequestParam(required = false) Long branchId) {
        return reportService.revenueByBranch(from, to, branchId);
    }
}
