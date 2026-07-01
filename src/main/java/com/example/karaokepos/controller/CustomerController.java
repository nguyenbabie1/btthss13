package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.CustomerRequest;
import com.example.karaokepos.dto.response.CustomerResponse;
import com.example.karaokepos.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CASHIER','MANAGER','ADMIN')")
    public List<CustomerResponse> findAll() { return customerService.findAll(); }

    @PostMapping
    @PreAuthorize("hasAnyRole('CASHIER','ADMIN')")
    public CustomerResponse create(@Valid @RequestBody CustomerRequest request) { return customerService.create(request); }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASHIER','ADMIN')")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) { return customerService.update(id, request); }
}
