package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.*;

public record RoomRequest(
        @NotNull Long branchId,
        @NotNull Long roomTypeId,
        @NotBlank String roomCode,
        @NotBlank String name
) {
}
