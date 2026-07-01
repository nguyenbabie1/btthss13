package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.PaymentRequest;
import com.example.karaokepos.dto.response.PaymentResponse;
import java.util.List;

public interface PaymentService {
    PaymentResponse pay(PaymentRequest request);
    List<PaymentResponse> findByInvoice(Long invoiceId);
}
