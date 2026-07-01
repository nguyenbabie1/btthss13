package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.PaymentRequest;
import com.example.karaokepos.dto.response.PaymentResponse;
import com.example.karaokepos.entity.Invoice;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.exception.ConflictException;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class PaymentServiceTest {
    @Mock InvoiceRepository invoiceRepository;
    @Mock PaymentRepository paymentRepository;
    @Mock EntityMapper mapper;
    @InjectMocks PaymentServiceImpl paymentService;

    @Test
    void thanhToanThanhCong() {
        // Thanh toán đủ tiền chuyển invoice sang PAID.
        var invoice = Invoice.builder().id(1L).totalAmount(BigDecimal.valueOf(100000)).paidAmount(BigDecimal.ZERO).status(InvoiceStatus.UNPAID).build();
        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(paymentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toPaymentResponse(any())).thenReturn(new PaymentResponse(1L, 1L, BigDecimal.valueOf(100000), "CASH", "SUCCESS", LocalDateTime.now()));

        var result = paymentService.pay(new PaymentRequest(1L, BigDecimal.valueOf(100000), PaymentMethod.CASH));

        assertEquals("SUCCESS", result.status());
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
    }

    @Test
    void khongChoThanhToanHoaDonDaPaid() {
        var invoice = Invoice.builder().id(1L).status(InvoiceStatus.PAID).build();
        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));

        assertThrows(ConflictException.class, () -> paymentService.pay(new PaymentRequest(1L, BigDecimal.TEN, PaymentMethod.CASH)));
    }
}
