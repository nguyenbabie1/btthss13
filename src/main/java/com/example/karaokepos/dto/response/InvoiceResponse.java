package com.example.karaokepos.dto.response;

import java.math.BigDecimal;

public record InvoiceResponse(Long id, Long roomSessionId, BigDecimal roomAmount, BigDecimal serviceAmount,
                              BigDecimal surchargeAmount, BigDecimal discountAmount, BigDecimal totalAmount,
                              BigDecimal paidAmount, String status) {
}
