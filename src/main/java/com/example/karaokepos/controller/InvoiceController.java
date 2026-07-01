package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.InvoiceRequest;
import com.example.karaokepos.dto.response.InvoiceResponse;
import com.example.karaokepos.service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {
    private final InvoiceService invoiceService;

    @PostMapping
    @PreAuthorize("hasRole('CASHIER')")
    public InvoiceResponse create(@Valid @RequestBody InvoiceRequest request) { return invoiceService.create(request); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER','MANAGER','ADMIN')")
    public InvoiceResponse getById(@PathVariable Long id) { return invoiceService.getById(id); }

    @PostMapping("/{id}/recalculate")
    @PreAuthorize("hasRole('CASHIER')")
    public InvoiceResponse recalculate(@PathVariable Long id) { return invoiceService.recalculate(id); }
}
