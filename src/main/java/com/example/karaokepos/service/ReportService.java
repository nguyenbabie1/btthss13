package com.example.karaokepos.service;

import com.example.karaokepos.dto.response.ReportResponse;
import java.time.LocalDate;

public interface ReportService {
    ReportResponse revenueByDay(LocalDate date, Long branchId);
    ReportResponse revenueByBranch(LocalDate from, LocalDate to, Long branchId);
}
