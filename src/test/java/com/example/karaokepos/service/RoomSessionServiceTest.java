package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.CheckInRequest;
import com.example.karaokepos.dto.response.RoomSessionResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.exception.BadRequestException;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.impl.RoomSessionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class RoomSessionServiceTest {
    @Mock RoomSessionRepository roomSessionRepository;
    @Mock BookingRepository bookingRepository;
    @Mock RoomRepository roomRepository;
    @Mock EntityMapper mapper;
    @InjectMocks RoomSessionServiceImpl roomSessionService;

    @Test
    void khongChoCheckInBookingChuaConfirmed() {
        // Booking chưa CONFIRMED không được check-in.
        var booking = Booking.builder().id(1L).status(BookingStatus.PENDING).build();
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThrows(BadRequestException.class, () -> roomSessionService.checkIn(new CheckInRequest(1L, 1L)));
    }

    @Test
    void checkOutHoanTatSession() {
        // Check-out ghi nhận trạng thái hoàn tất; tiền phòng theo giờ được kiểm tra ở InvoiceServiceTest.
        var room = Room.builder().id(1L).status(RoomStatus.OCCUPIED).build();
        var booking = Booking.builder().id(1L).build();
        var session = RoomSession.builder().id(1L).booking(booking).room(room).actualCheckInTime(LocalDateTime.now().minusHours(2)).status(RoomSessionStatus.IN_PROGRESS).build();
        when(roomSessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(roomSessionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toRoomSessionResponse(any())).thenReturn(new RoomSessionResponse(1L, 1L, 1L, session.getActualCheckInTime(), LocalDateTime.now(), "COMPLETED"));

        var result = roomSessionService.checkOut(1L);

        assertEquals("COMPLETED", result.status());
        assertEquals(RoomStatus.CLEANING, room.getStatus());
    }
}
