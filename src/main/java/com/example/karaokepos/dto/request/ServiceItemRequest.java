package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ServiceItemRequest(
        @NotNull Long categoryId,
        @NotNull Long branchId,
        @NotBlank String name,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @NotBlank String unit
) {
}
