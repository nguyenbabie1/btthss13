package com.example.karaokepos.dto.response;

import java.math.BigDecimal;

public record ReportResponse(String type, Long branchId, String from, String to, BigDecimal totalRevenue) {
}
