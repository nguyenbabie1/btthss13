package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.*;
import com.example.karaokepos.dto.response.RoomResponse;
import java.time.LocalDateTime;
import java.util.List;

public interface RoomService {
    List<RoomResponse> findAll();
    List<RoomResponse> findAvailable(Long branchId, LocalDateTime startTime, LocalDateTime endTime);
    RoomResponse create(RoomRequest request);
    RoomResponse update(Long id, RoomRequest request);
    RoomResponse updateStatus(Long id, StatusUpdateRequest request);
}
