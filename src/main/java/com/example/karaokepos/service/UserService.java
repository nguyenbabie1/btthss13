package com.example.karaokepos.service;

import com.example.karaokepos.dto.request.UserRequest;
import com.example.karaokepos.dto.response.UserResponse;
import java.util.List;

public interface UserService {
    List<UserResponse> findAll();
    UserResponse create(UserRequest request);
    UserResponse update(Long id, UserRequest request);
}
