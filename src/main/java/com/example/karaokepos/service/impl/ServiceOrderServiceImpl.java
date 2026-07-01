package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.*;
import com.example.karaokepos.dto.response.*;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.exception.*;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.ServiceOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceOrderServiceImpl implements ServiceOrderService {
    private final ServiceItemRepository serviceItemRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final BranchRepository branchRepository;
    private final RoomSessionRepository roomSessionRepository;
    private final ServiceOrderRepository serviceOrderRepository;
    private final EntityMapper mapper;

    @Transactional
    public ServiceItemResponse createServiceItem(ServiceItemRequest r) {
        ServiceItem item = ServiceItem.builder()
                .category(serviceCategoryRepository.findById(r.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found")))
                .branch(branchRepository.findById(r.branchId()).orElseThrow(() -> new ResourceNotFoundException("Branch not found")))
                .name(r.name()).price(r.price()).unit(r.unit()).status(ActiveStatus.ACTIVE).build();
        return mapper.toServiceItemResponse(serviceItemRepository.save(item));
    }

    public List<ServiceItemResponse> findServiceItems(Long branchId) {
        List<ServiceItem> items = branchId == null ? serviceItemRepository.findAll() : serviceItemRepository.findByBranchId(branchId);
        return items.stream().map(mapper::toServiceItemResponse).toList();
    }

    @Transactional
    public ServiceItemResponse updateServiceItem(Long id, ServiceItemRequest r) {
        ServiceItem item = serviceItemRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Service item not found"));
        item.setCategory(serviceCategoryRepository.findById(r.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found")));
        item.setBranch(branchRepository.findById(r.branchId()).orElseThrow(() -> new ResourceNotFoundException("Branch not found")));
        item.setName(r.name()); item.setPrice(r.price()); item.setUnit(r.unit());
        return mapper.toServiceItemResponse(serviceItemRepository.save(item));
    }

    @Transactional
    public ServiceOrderResponse createOrder(ServiceOrderRequest r) {
        RoomSession session = roomSessionRepository.findById(r.roomSessionId()).orElseThrow(() -> new ResourceNotFoundException("Room session not found"));
        if (session.getStatus() != RoomSessionStatus.IN_PROGRESS) throw new BadRequestException("Service order requires active room session");
        ServiceOrder order = ServiceOrder.builder().roomSession(session).status(ServiceOrderStatus.PENDING).orderedAt(LocalDateTime.now()).totalAmount(BigDecimal.ZERO).build();
        BigDecimal total = BigDecimal.ZERO;
        for (ServiceOrderRequest.Item requestItem : r.items()) {
            ServiceItem item = serviceItemRepository.findById(requestItem.serviceItemId()).orElseThrow(() -> new ResourceNotFoundException("Service item not found"));
            if (item.getStatus() != ActiveStatus.ACTIVE) throw new BadRequestException("Service item is inactive");
            BigDecimal line = item.getPrice().multiply(BigDecimal.valueOf(requestItem.quantity()));
            order.getItems().add(ServiceOrderItem.builder().serviceOrder(order).serviceItem(item).quantity(requestItem.quantity()).unitPrice(item.getPrice()).lineTotal(line).note(requestItem.note()).build());
            total = total.add(line);
        }
        order.setTotalAmount(total);
        return mapper.toServiceOrderResponse(serviceOrderRepository.save(order));
    }

    @Transactional
    public ServiceOrderResponse updateStatus(Long id, StatusUpdateRequest r) {
        ServiceOrder order = serviceOrderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Service order not found"));
        order.setStatus(ServiceOrderStatus.valueOf(r.status()));
        return mapper.toServiceOrderResponse(serviceOrderRepository.save(order));
    }

    public List<ServiceOrderResponse> findByRoomSession(Long roomSessionId) {
        return serviceOrderRepository.findByRoomSessionId(roomSessionId).stream().map(mapper::toServiceOrderResponse).toList();
    }
}
