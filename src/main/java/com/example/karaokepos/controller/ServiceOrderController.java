package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.*;
import com.example.karaokepos.dto.response.*;
import com.example.karaokepos.service.ServiceOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ServiceOrderController {
    private final ServiceOrderService serviceOrderService;

    @GetMapping("/api/service-items")
    @PreAuthorize("hasAnyRole('STAFF','CASHIER','MANAGER','ADMIN')")
    public List<ServiceItemResponse> items(@RequestParam(required = false) Long branchId) { return serviceOrderService.findServiceItems(branchId); }

    @PostMapping("/api/service-items")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ServiceItemResponse createItem(@Valid @RequestBody ServiceItemRequest request) { return serviceOrderService.createServiceItem(request); }

    @PutMapping("/api/service-items/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ServiceItemResponse updateItem(@PathVariable Long id, @Valid @RequestBody ServiceItemRequest request) { return serviceOrderService.updateServiceItem(id, request); }

    @PostMapping("/api/service-orders")
    @PreAuthorize("hasAnyRole('STAFF','CASHIER')")
    public ServiceOrderResponse createOrder(@Valid @RequestBody ServiceOrderRequest request) { return serviceOrderService.createOrder(request); }

    @PatchMapping("/api/service-orders/{id}/status")
    @PreAuthorize("hasRole('STAFF')")
    public ServiceOrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { return serviceOrderService.updateStatus(id, request); }

    @GetMapping("/api/service-orders")
    @PreAuthorize("hasAnyRole('STAFF','CASHIER','MANAGER')")
    public List<ServiceOrderResponse> findBySession(@RequestParam Long roomSessionId) { return serviceOrderService.findByRoomSession(roomSessionId); }
}
