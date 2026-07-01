package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.CreateBookingRequest;
import com.example.karaokepos.dto.response.BookingResponse;
import com.example.karaokepos.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CASHIER','MANAGER','ADMIN')")
    public List<BookingResponse> findAll() { return bookingService.findAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER','MANAGER','ADMIN')")
    public BookingResponse getById(@PathVariable Long id) { return bookingService.getById(id); }

    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER')")
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request) { return bookingService.create(request); }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasRole('CASHIER')")
    public BookingResponse confirm(@PathVariable Long id) { return bookingService.confirm(id); }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER')")
    public BookingResponse cancel(@PathVariable Long id) { return bookingService.cancel(id); }
}
