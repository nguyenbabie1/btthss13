package com.example.karaokepos.controller;

import com.example.karaokepos.dto.request.UserRequest;
import com.example.karaokepos.dto.response.UserResponse;
import com.example.karaokepos.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    private final UserService userService;

    @GetMapping
    public List<UserResponse> findAll() { return userService.findAll(); }

    @PostMapping
    public UserResponse create(@Valid @RequestBody UserRequest request) { return userService.create(request); }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) { return userService.update(id, request); }
}
