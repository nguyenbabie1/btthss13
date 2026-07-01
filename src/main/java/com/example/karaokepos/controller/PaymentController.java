package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.PaymentRequest;
import com.example.karaokepos.dto.response.PaymentResponse;
import com.example.karaokepos.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasRole('CASHIER')")
    public PaymentResponse pay(@Valid @RequestBody PaymentRequest request) { return paymentService.pay(request); }

    @GetMapping
    @PreAuthorize("hasAnyRole('CASHIER','MANAGER','ADMIN')")
    public List<PaymentResponse> findByInvoice(@RequestParam Long invoiceId) { return paymentService.findByInvoice(invoiceId); }
}
