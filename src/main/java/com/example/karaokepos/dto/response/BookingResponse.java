package com.example.karaokepos.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(Long id, Long customerId, Long branchId, List<Long> roomIds, LocalDateTime startTime, LocalDateTime endTime, String status) {
}
