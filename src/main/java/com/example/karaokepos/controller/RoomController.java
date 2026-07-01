package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.*;
import com.example.karaokepos.dto.response.RoomResponse;
import com.example.karaokepos.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER','MANAGER','ADMIN','STAFF')")
    public List<RoomResponse> findAll() { return roomService.findAll(); }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER','MANAGER','ADMIN')")
    public List<RoomResponse> available(@RequestParam Long branchId,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return roomService.findAvailable(branchId, startTime, endTime);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public RoomResponse create(@Valid @RequestBody RoomRequest request) { return roomService.create(request); }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) { return roomService.update(id, request); }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('STAFF','MANAGER','ADMIN')")
    public RoomResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { return roomService.updateStatus(id, request); }
}
