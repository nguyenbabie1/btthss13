package com.example.karaokepos.dto.response;

import java.math.BigDecimal;

public record ServiceItemResponse(Long id, Long categoryId, Long branchId, String name, BigDecimal price, String unit, String status) {
}
