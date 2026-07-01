package com.example.karaokepos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(Long id, Long invoiceId, BigDecimal amount, String paymentMethod, String status, LocalDateTime paidAt) {
}
