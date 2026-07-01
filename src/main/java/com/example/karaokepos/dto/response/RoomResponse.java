package com.example.karaokepos.dto.response;

import java.math.BigDecimal;

public record RoomResponse(Long id, Long branchId, Long roomTypeId, String roomCode, String name, String status, BigDecimal hourlyRate) {
}
