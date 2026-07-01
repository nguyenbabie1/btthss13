package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.CreateBookingRequest;
import com.example.karaokepos.dto.response.BookingResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.BookingStatus;
import com.example.karaokepos.exception.*;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final BranchRepository branchRepository;
    private final RoomRepository roomRepository;
    private final EntityMapper mapper;

    @Transactional
    public BookingResponse create(CreateBookingRequest r) {
        if (!r.endTime().isAfter(r.startTime())) throw new BadRequestException("End time must be after start time");
        for (Long roomId : r.roomIds()) {
            if (bookingRepository.existsOverlappingBooking(roomId, r.startTime(), r.endTime(), List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED))) {
                throw new ConflictException("Room " + roomId + " is already booked in selected time");
            }
        }
        Booking booking = Booking.builder()
                .customer(customerRepository.findById(r.customerId()).orElseThrow(() -> new ResourceNotFoundException("Customer not found")))
                .branch(branchRepository.findById(r.branchId()).orElseThrow(() -> new ResourceNotFoundException("Branch not found")))
                .startTime(r.startTime()).endTime(r.endTime()).note(r.note()).status(BookingStatus.PENDING).build();
        for (Long roomId : r.roomIds()) {
            Room room = roomRepository.findById(roomId).orElseThrow(() -> new ResourceNotFoundException("Room not found"));
            booking.getBookingRooms().add(BookingRoom.builder().booking(booking).room(room).expectedHourlyRate(room.getRoomType().getHourlyRate()).build());
        }
        return mapper.toBookingResponse(bookingRepository.save(booking));
    }

    public BookingResponse getById(Long id) {
        return mapper.toBookingResponse(bookingRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found")));
    }

    public List<BookingResponse> findAll() {
        return bookingRepository.findAll().stream().map(mapper::toBookingResponse).toList();
    }

    @Transactional
    public BookingResponse confirm(Long id) {
        Booking b = bookingRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (b.getStatus() != BookingStatus.PENDING) throw new BadRequestException("Only PENDING booking can be confirmed");
        b.setStatus(BookingStatus.CONFIRMED);
        return mapper.toBookingResponse(bookingRepository.save(b));
    }

    @Transactional
    public BookingResponse cancel(Long id) {
        Booking b = bookingRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (b.getStatus() == BookingStatus.COMPLETED) throw new BadRequestException("Completed booking cannot be cancelled");
        b.setStatus(BookingStatus.CANCELLED);
        return mapper.toBookingResponse(bookingRepository.save(b));
    }
}
