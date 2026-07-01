package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.CheckInRequest;
import com.example.karaokepos.dto.response.RoomSessionResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.exception.*;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.RoomSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RoomSessionServiceImpl implements RoomSessionService {
    private final RoomSessionRepository roomSessionRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final EntityMapper mapper;

    @Transactional
    public RoomSessionResponse checkIn(CheckInRequest r) {
        Booking booking = bookingRepository.findById(r.bookingId()).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (booking.getStatus() != BookingStatus.CONFIRMED) throw new BadRequestException("Booking must be CONFIRMED before check-in");
        Room room = roomRepository.findById(r.roomId()).orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        roomSessionRepository.findByRoomIdAndStatus(room.getId(), RoomSessionStatus.IN_PROGRESS).ifPresent(s -> { throw new ConflictException("Room already has active session"); });
        room.setStatus(RoomStatus.OCCUPIED);
        RoomSession session = roomSessionRepository.save(RoomSession.builder().booking(booking).room(room).actualCheckInTime(LocalDateTime.now()).status(RoomSessionStatus.IN_PROGRESS).build());
        return mapper.toRoomSessionResponse(session);
    }

    @Transactional
    public RoomSessionResponse checkOut(Long id) {
        RoomSession s = roomSessionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Room session not found"));
        if (s.getStatus() != RoomSessionStatus.IN_PROGRESS) throw new BadRequestException("Only active session can be checked out");
        s.setActualCheckOutTime(LocalDateTime.now());
        s.setStatus(RoomSessionStatus.COMPLETED);
        s.getRoom().setStatus(RoomStatus.CLEANING);
        return mapper.toRoomSessionResponse(roomSessionRepository.save(s));
    }

    public RoomSessionResponse getById(Long id) {
        return mapper.toRoomSessionResponse(roomSessionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Room session not found")));
    }
}
