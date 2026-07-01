package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public record CreateBookingRequest(
        @NotNull Long customerId,
        @NotNull Long branchId,
        @NotEmpty List<Long> roomIds,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        String note
) {
}
