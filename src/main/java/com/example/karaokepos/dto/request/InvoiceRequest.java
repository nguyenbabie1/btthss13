package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record InvoiceRequest(
        @NotNull Long roomSessionId,
        @DecimalMin("0.0") BigDecimal surchargeAmount,
        @DecimalMin("0.0") BigDecimal discountAmount,
        String promotionCode
) {
}
