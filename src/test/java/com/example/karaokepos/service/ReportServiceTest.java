package com.example.karaokepos.service;

import com.example.karaokepos.enums.InvoiceStatus;
import com.example.karaokepos.repository.InvoiceRepository;
import com.example.karaokepos.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class ReportServiceTest {
    @Mock InvoiceRepository invoiceRepository;
    @InjectMocks ReportServiceImpl reportService;

    @Test
    void baoCaoDoanhThuTheoNgay() {
        // Báo cáo ngày chỉ tính hóa đơn PAID.
        when(invoiceRepository.revenueBetween(any(), any(), eq(InvoiceStatus.PAID))).thenReturn(BigDecimal.valueOf(500000));
        var result = reportService.revenueByDay(LocalDate.of(2026, 7, 1), null);
        assertEquals(BigDecimal.valueOf(500000), result.totalRevenue());
    }

    @Test
    void baoCaoDoanhThuTheoChiNhanh() {
        when(invoiceRepository.revenueByBranchBetween(eq(1L), any(), any(), eq(InvoiceStatus.PAID))).thenReturn(BigDecimal.valueOf(700000));
        var result = reportService.revenueByBranch(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 31), 1L);
        assertEquals(BigDecimal.valueOf(700000), result.totalRevenue());
    }
}
