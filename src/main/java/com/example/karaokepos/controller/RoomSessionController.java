package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.CheckInRequest;
import com.example.karaokepos.dto.response.RoomSessionResponse;
import com.example.karaokepos.service.RoomSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/room-sessions")
@RequiredArgsConstructor
public class RoomSessionController {
    private final RoomSessionService roomSessionService;

    @PostMapping("/check-in")
    @PreAuthorize("hasRole('CASHIER')")
    public RoomSessionResponse checkIn(@Valid @RequestBody CheckInRequest request) { return roomSessionService.checkIn(request); }

    @PostMapping("/{id}/check-out")
    @PreAuthorize("hasRole('CASHIER')")
    public RoomSessionResponse checkOut(@PathVariable Long id) { return roomSessionService.checkOut(id); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASHIER','STAFF','MANAGER','ADMIN')")
    public RoomSessionResponse getById(@PathVariable Long id) { return roomSessionService.getById(id); }
}
