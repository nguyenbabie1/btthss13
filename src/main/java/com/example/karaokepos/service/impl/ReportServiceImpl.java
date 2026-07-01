package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.response.ReportResponse;
import com.example.karaokepos.enums.InvoiceStatus;
import com.example.karaokepos.repository.InvoiceRepository;
import com.example.karaokepos.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    private final InvoiceRepository invoiceRepository;

    public ReportResponse revenueByDay(LocalDate date, Long branchId) {
        var from = date.atStartOfDay();
        var to = date.plusDays(1).atStartOfDay();
        var revenue = branchId == null
                ? invoiceRepository.revenueBetween(from, to, InvoiceStatus.PAID)
                : invoiceRepository.revenueByBranchBetween(branchId, from, to, InvoiceStatus.PAID);
        return new ReportResponse("DAILY", branchId, from.toString(), to.toString(), revenue);
    }

    public ReportResponse revenueByBranch(LocalDate fromDate, LocalDate toDate, Long branchId) {
        var from = fromDate.atStartOfDay();
        var to = toDate.plusDays(1).atStartOfDay();
        var revenue = branchId == null
                ? invoiceRepository.revenueBetween(from, to, InvoiceStatus.PAID)
                : invoiceRepository.revenueByBranchBetween(branchId, from, to, InvoiceStatus.PAID);
        return new ReportResponse("BRANCH", branchId, from.toString(), to.toString(), revenue);
    }
}
