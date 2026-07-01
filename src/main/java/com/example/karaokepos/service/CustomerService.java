package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.CustomerRequest;
import com.example.karaokepos.dto.response.CustomerResponse;
import java.util.List;

public interface CustomerService {
    List<CustomerResponse> findAll();
    CustomerResponse create(CustomerRequest request);
    CustomerResponse update(Long id, CustomerRequest request);
}
