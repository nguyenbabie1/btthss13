package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.*;
import com.example.karaokepos.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
