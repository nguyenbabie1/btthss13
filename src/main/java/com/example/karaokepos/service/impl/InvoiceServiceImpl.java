package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.InvoiceRequest;
import com.example.karaokepos.dto.response.InvoiceResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.exception.*;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {
    private final InvoiceRepository invoiceRepository;
    private final RoomSessionRepository roomSessionRepository;
    private final ServiceOrderRepository serviceOrderRepository;
    private final PromotionRepository promotionRepository;
    private final EntityMapper mapper;

    @Transactional
    public InvoiceResponse create(InvoiceRequest r) {
        if (invoiceRepository.findByRoomSessionId(r.roomSessionId()).isPresent()) throw new ConflictException("Invoice already exists for room session");
        RoomSession s = roomSessionRepository.findById(r.roomSessionId()).orElseThrow(() -> new ResourceNotFoundException("Room session not found"));
        BigDecimal roomAmount = calculateRoomAmount(s);
        BigDecimal serviceAmount = serviceOrderRepository.sumServiceAmountByRoomSessionId(s.getId());
        BigDecimal surcharge = r.surchargeAmount() == null ? BigDecimal.ZERO : r.surchargeAmount();
        BigDecimal discount = r.discountAmount() == null ? BigDecimal.ZERO : r.discountAmount();
        Promotion promotion = null;
        if (r.promotionCode() != null && !r.promotionCode().isBlank()) {
            promotion = promotionRepository.findByCode(r.promotionCode()).orElseThrow(() -> new ResourceNotFoundException("Promotion not found"));
            discount = discount.add(promotion.getDiscountValue());
        }
        BigDecimal total = roomAmount.add(serviceAmount).add(surcharge).subtract(discount).max(BigDecimal.ZERO);
        Invoice invoice = Invoice.builder().roomSession(s).promotion(promotion).roomAmount(roomAmount).serviceAmount(serviceAmount)
                .surchargeAmount(surcharge).discountAmount(discount).totalAmount(total).paidAmount(BigDecimal.ZERO)
                .status(InvoiceStatus.UNPAID).issuedAt(LocalDateTime.now()).build();
        return mapper.toInvoiceResponse(invoiceRepository.save(invoice));
    }

    public InvoiceResponse getById(Long id) {
        return mapper.toInvoiceResponse(invoiceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invoice not found")));
    }

    @Transactional
    public InvoiceResponse recalculate(Long id) {
        Invoice invoice = invoiceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        invoice.setRoomAmount(calculateRoomAmount(invoice.getRoomSession()));
        invoice.setServiceAmount(serviceOrderRepository.sumServiceAmountByRoomSessionId(invoice.getRoomSession().getId()));
        invoice.setTotalAmount(invoice.getRoomAmount().add(invoice.getServiceAmount()).add(invoice.getSurchargeAmount()).subtract(invoice.getDiscountAmount()).max(BigDecimal.ZERO));
        return mapper.toInvoiceResponse(invoiceRepository.save(invoice));
    }

    private BigDecimal calculateRoomAmount(RoomSession s) {
        LocalDateTime out = s.getActualCheckOutTime() == null ? LocalDateTime.now() : s.getActualCheckOutTime();
        long minutes = Math.max(1, Duration.between(s.getActualCheckInTime(), out).toMinutes());
        BigDecimal hours = BigDecimal.valueOf(Math.ceil(minutes / 60.0));
        return s.getRoom().getRoomType().getHourlyRate().multiply(hours);
    }
}
