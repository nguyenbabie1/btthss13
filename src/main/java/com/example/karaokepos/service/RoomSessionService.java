package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.CheckInRequest;
import com.example.karaokepos.dto.response.RoomSessionResponse;

public interface RoomSessionService {
    RoomSessionResponse checkIn(CheckInRequest request);
    RoomSessionResponse checkOut(Long id);
    RoomSessionResponse getById(Long id);
}
