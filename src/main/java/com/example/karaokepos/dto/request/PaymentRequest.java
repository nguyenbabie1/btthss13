package com.example.karaokepos.dto.request;

import com.example.karaokepos.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequest(@NotNull Long invoiceId, @NotNull @DecimalMin("0.01") BigDecimal amount, @NotNull PaymentMethod paymentMethod) {
}
