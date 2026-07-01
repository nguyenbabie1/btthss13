package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.NotNull;

public record CheckInRequest(@NotNull Long bookingId, @NotNull Long roomId) {
}
