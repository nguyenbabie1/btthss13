package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.InvoiceRequest;
import com.example.karaokepos.dto.response.InvoiceResponse;

public interface InvoiceService {
    InvoiceResponse create(InvoiceRequest request);
    InvoiceResponse getById(Long id);
    InvoiceResponse recalculate(Long id);
}
