package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.*;
import com.example.karaokepos.dto.response.*;
import java.util.List;

public interface ServiceOrderService {
    ServiceItemResponse createServiceItem(ServiceItemRequest request);
    List<ServiceItemResponse> findServiceItems(Long branchId);
    ServiceItemResponse updateServiceItem(Long id, ServiceItemRequest request);
    ServiceOrderResponse createOrder(ServiceOrderRequest request);
    ServiceOrderResponse updateStatus(Long id, StatusUpdateRequest request);
    List<ServiceOrderResponse> findByRoomSession(Long roomSessionId);
}
