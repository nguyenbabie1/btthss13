package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.CreateBookingRequest;
import com.example.karaokepos.dto.response.BookingResponse;
import java.util.List;

public interface BookingService {
    BookingResponse create(CreateBookingRequest request);
    BookingResponse getById(Long id);
    List<BookingResponse> findAll();
    BookingResponse confirm(Long id);
    BookingResponse cancel(Long id);
}
