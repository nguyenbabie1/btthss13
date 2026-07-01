package com.example.karaokepos.mapper;

import com.example.karaokepos.dto.response.*;
import com.example.karaokepos.entity.*;
import org.springframework.stereotype.Component;

@Component
public class EntityMapper {
    public UserResponse toUserResponse(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole().getCode(), u.getStatus().name());
    }

    public BranchResponse toBranchResponse(Branch b) {
        return new BranchResponse(b.getId(), b.getName(), b.getAddress(), b.getPhone(), b.getStatus().name());
    }

    public RoomResponse toRoomResponse(Room r) {
        return new RoomResponse(r.getId(), r.getBranch().getId(), r.getRoomType().getId(), r.getRoomCode(), r.getName(), r.getStatus().name(), r.getRoomType().getHourlyRate());
    }

    public CustomerResponse toCustomerResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getFullName(), c.getPhone(), c.getEmail());
    }

    public BookingResponse toBookingResponse(Booking b) {
        return new BookingResponse(b.getId(), b.getCustomer().getId(), b.getBranch().getId(),
                b.getBookingRooms().stream().map(br -> br.getRoom().getId()).toList(),
                b.getStartTime(), b.getEndTime(), b.getStatus().name());
    }

    public RoomSessionResponse toRoomSessionResponse(RoomSession s) {
        return new RoomSessionResponse(s.getId(), s.getBooking().getId(), s.getRoom().getId(), s.getActualCheckInTime(), s.getActualCheckOutTime(), s.getStatus().name());
    }

    public ServiceItemResponse toServiceItemResponse(ServiceItem i) {
        return new ServiceItemResponse(i.getId(), i.getCategory().getId(), i.getBranch().getId(), i.getName(), i.getPrice(), i.getUnit(), i.getStatus().name());
    }

    public ServiceOrderResponse toServiceOrderResponse(ServiceOrder o) {
        return new ServiceOrderResponse(o.getId(), o.getRoomSession().getId(), o.getStatus().name(), o.getTotalAmount(),
                o.getItems().stream().map(i -> new ServiceOrderResponse.Item(i.getServiceItem().getId(), i.getServiceItem().getName(), i.getQuantity(), i.getUnitPrice(), i.getLineTotal())).toList());
    }

    public InvoiceResponse toInvoiceResponse(Invoice i) {
        return new InvoiceResponse(i.getId(), i.getRoomSession().getId(), i.getRoomAmount(), i.getServiceAmount(), i.getSurchargeAmount(), i.getDiscountAmount(), i.getTotalAmount(), i.getPaidAmount(), i.getStatus().name());
    }

    public PaymentResponse toPaymentResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getInvoice().getId(), p.getAmount(), p.getPaymentMethod().name(), p.getStatus().name(), p.getPaidAt());
    }
}
