package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.ServiceOrderRequest;
import com.example.karaokepos.dto.response.ServiceOrderResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.impl.ServiceOrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class ServiceOrderServiceTest {
    @Mock ServiceItemRepository serviceItemRepository;
    @Mock ServiceCategoryRepository serviceCategoryRepository;
    @Mock BranchRepository branchRepository;
    @Mock RoomSessionRepository roomSessionRepository;
    @Mock ServiceOrderRepository serviceOrderRepository;
    @Mock EntityMapper mapper;
    @InjectMocks ServiceOrderServiceImpl serviceOrderService;

    @Test
    void goiMonThanhCong() {
        // Gọi món thành công và tính tổng tiền dịch vụ.
        var session = RoomSession.builder().id(1L).status(RoomSessionStatus.IN_PROGRESS).build();
        var item = ServiceItem.builder().id(1L).name("Beer").price(BigDecimal.valueOf(30000)).status(ActiveStatus.ACTIVE).build();
        when(roomSessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(serviceItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(serviceOrderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toServiceOrderResponse(any())).thenReturn(new ServiceOrderResponse(1L, 1L, "PENDING", BigDecimal.valueOf(60000), List.of()));

        var result = serviceOrderService.createOrder(new ServiceOrderRequest(1L, List.of(new ServiceOrderRequest.Item(1L, 2, null))));

        assertEquals(BigDecimal.valueOf(60000), result.totalAmount());
    }
}
