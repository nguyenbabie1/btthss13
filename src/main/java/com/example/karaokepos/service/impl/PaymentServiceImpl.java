package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.PaymentRequest;
import com.example.karaokepos.dto.response.PaymentResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.*;
import com.example.karaokepos.exception.*;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final EntityMapper mapper;

    @Transactional
    public PaymentResponse pay(PaymentRequest r) {
        Invoice invoice = invoiceRepository.findById(r.invoiceId()).orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        if (invoice.getStatus() == InvoiceStatus.PAID) throw new ConflictException("Invoice already paid");
        Payment payment = paymentRepository.save(Payment.builder().invoice(invoice).amount(r.amount()).paymentMethod(r.paymentMethod()).status(PaymentStatus.SUCCESS).paidAt(LocalDateTime.now()).build());
        invoice.setPaidAmount(invoice.getPaidAmount().add(r.amount()));
        invoice.setStatus(invoice.getPaidAmount().compareTo(invoice.getTotalAmount()) >= 0 ? InvoiceStatus.PAID : InvoiceStatus.PARTIALLY_PAID);
        invoiceRepository.save(invoice);
        return mapper.toPaymentResponse(payment);
    }

    public List<PaymentResponse> findByInvoice(Long invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId).stream().map(mapper::toPaymentResponse).toList();
    }
}
