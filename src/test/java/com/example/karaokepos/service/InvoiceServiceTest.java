package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.InvoiceRequest;
import com.example.karaokepos.dto.response.InvoiceResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.RoomSessionStatus;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.impl.InvoiceServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class InvoiceServiceTest {
    @Mock InvoiceRepository invoiceRepository;
    @Mock RoomSessionRepository roomSessionRepository;
    @Mock ServiceOrderRepository serviceOrderRepository;
    @Mock PromotionRepository promotionRepository;
    @Mock EntityMapper mapper;
    @InjectMocks InvoiceServiceImpl invoiceService;

    @Test
    void tinhTongHoaDonGomTienPhongVaDichVu() {
        // 2 giờ phòng x 200000 + 60000 dịch vụ = 460000.
        var roomType = RoomType.builder().hourlyRate(BigDecimal.valueOf(200000)).build();
        var room = Room.builder().id(1L).roomType(roomType).build();
        var session = RoomSession.builder().id(1L).room(room).actualCheckInTime(LocalDateTime.now().minusHours(2)).actualCheckOutTime(LocalDateTime.now()).status(RoomSessionStatus.COMPLETED).build();
        when(invoiceRepository.findByRoomSessionId(1L)).thenReturn(Optional.empty());
        when(roomSessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(serviceOrderRepository.sumServiceAmountByRoomSessionId(1L)).thenReturn(BigDecimal.valueOf(60000));
        when(invoiceRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toInvoiceResponse(any())).thenReturn(new InvoiceResponse(1L, 1L, BigDecimal.valueOf(400000), BigDecimal.valueOf(60000), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.valueOf(460000), BigDecimal.ZERO, "UNPAID"));

        var result = invoiceService.create(new InvoiceRequest(1L, BigDecimal.ZERO, BigDecimal.ZERO, null));

        assertEquals(BigDecimal.valueOf(460000), result.totalAmount());
    }
}
