package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.*;
import com.example.karaokepos.dto.response.RoomResponse;
import com.example.karaokepos.entity.Room;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.exception.ResourceNotFoundException;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final BranchRepository branchRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final BookingRepository bookingRepository;
    private final EntityMapper mapper;

    public List<RoomResponse> findAll() {
        return roomRepository.findAll().stream().map(mapper::toRoomResponse).toList();
    }

    public List<RoomResponse> findAvailable(Long branchId, LocalDateTime startTime, LocalDateTime endTime) {
        return roomRepository.findByBranchIdAndStatus(branchId, RoomStatus.AVAILABLE).stream()
                .filter(room -> !bookingRepository.existsOverlappingBooking(room.getId(), startTime, endTime, List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)))
                .map(mapper::toRoomResponse)
                .toList();
    }

    @Transactional
    public RoomResponse create(RoomRequest r) {
        Room room = Room.builder()
                .branch(branchRepository.findById(r.branchId()).orElseThrow(() -> new ResourceNotFoundException("Branch not found")))
                .roomType(roomTypeRepository.findById(r.roomTypeId()).orElseThrow(() -> new ResourceNotFoundException("Room type not found")))
                .roomCode(r.roomCode()).name(r.name()).status(RoomStatus.AVAILABLE).build();
        return mapper.toRoomResponse(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse update(Long id, RoomRequest r) {
        Room room = roomRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        room.setBranch(branchRepository.findById(r.branchId()).orElseThrow(() -> new ResourceNotFoundException("Branch not found")));
        room.setRoomType(roomTypeRepository.findById(r.roomTypeId()).orElseThrow(() -> new ResourceNotFoundException("Room type not found")));
        room.setRoomCode(r.roomCode()); room.setName(r.name());
        return mapper.toRoomResponse(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse updateStatus(Long id, StatusUpdateRequest request) {
        Room room = roomRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        room.setStatus(RoomStatus.valueOf(request.status()));
        return mapper.toRoomResponse(roomRepository.save(room));
    }
}
