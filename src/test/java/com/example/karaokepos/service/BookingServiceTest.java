package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.CreateBookingRequest;
import com.example.karaokepos.dto.response.BookingResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.exception.ConflictException;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.impl.BookingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BookingServiceTest {
    @Mock BookingRepository bookingRepository;
    @Mock CustomerRepository customerRepository;
    @Mock BranchRepository branchRepository;
    @Mock RoomRepository roomRepository;
    @Mock EntityMapper mapper;
    @InjectMocks BookingServiceImpl bookingService;

    @Test
    void taoBookingThanhCong() {
        // Tạo booking thành công khi phòng không bị trùng thời gian.
        var start = LocalDateTime.now().plusDays(1);
        var end = start.plusHours(2);
        var customer = Customer.builder().id(1L).build();
        var branch = Branch.builder().id(1L).build();
        var roomType = RoomType.builder().id(1L).hourlyRate(BigDecimal.valueOf(200000)).build();
        var room = Room.builder().id(1L).roomType(roomType).build();
        var response = new BookingResponse(10L, 1L, 1L, List.of(1L), start, end, "PENDING");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(bookingRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toBookingResponse(any())).thenReturn(response);

        var result = bookingService.create(new CreateBookingRequest(1L, 1L, List.of(1L), start, end, null));

        assertEquals("PENDING", result.status());
        verify(bookingRepository).save(any());
    }

    @Test
    void khongChoDatPhongTrungThoiGian() {
        // Rule bắt buộc: không cho đặt phòng trùng thời gian.
        var start = LocalDateTime.now().plusDays(1);
        var end = start.plusHours(2);
        when(bookingRepository.existsOverlappingBooking(eq(1L), eq(start), eq(end), anyCollection())).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> bookingService.create(new CreateBookingRequest(1L, 1L, List.of(1L), start, end, null)));
    }
}
