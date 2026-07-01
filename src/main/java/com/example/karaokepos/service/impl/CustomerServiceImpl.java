package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.CustomerRequest;
import com.example.karaokepos.dto.response.CustomerResponse;
import com.example.karaokepos.entity.Customer;
import com.example.karaokepos.exception.*;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.CustomerRepository;
import com.example.karaokepos.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final EntityMapper mapper;

    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream().map(mapper::toCustomerResponse).toList();
    }

    @Transactional
    public CustomerResponse create(CustomerRequest r) {
        if (customerRepository.existsByPhone(r.phone())) throw new ConflictException("Phone already exists");
        return mapper.toCustomerResponse(customerRepository.save(Customer.builder().fullName(r.fullName()).phone(r.phone()).email(r.email()).build()));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest r) {
        Customer c = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        c.setFullName(r.fullName()); c.setPhone(r.phone()); c.setEmail(r.email());
        return mapper.toCustomerResponse(customerRepository.save(c));
    }
}
