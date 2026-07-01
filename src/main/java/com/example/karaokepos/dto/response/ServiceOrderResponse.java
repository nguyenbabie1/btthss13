package com.example.karaokepos.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ServiceOrderResponse(Long id, Long roomSessionId, String status, BigDecimal totalAmount, List<Item> items) {
    public record Item(Long serviceItemId, String name, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    }
}
