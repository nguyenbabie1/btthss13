package com.example.karaokepos.dto.response;

import java.time.LocalDateTime;

public record RoomSessionResponse(Long id, Long bookingId, Long roomId, LocalDateTime actualCheckInTime, LocalDateTime actualCheckOutTime, String status) {
}
