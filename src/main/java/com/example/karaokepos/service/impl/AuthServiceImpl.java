package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.*;
import com.example.karaokepos.dto.response.AuthResponse;
import com.example.karaokepos.entity.*;
import com.example.karaokepos.enums.UserStatus;
import com.example.karaokepos.exception.ConflictException;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.security.*;
import com.example.karaokepos.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already exists");
        }
        Role role = roleRepository.findByCode("CUSTOMER")
                .orElseGet(() -> roleRepository.save(Role.builder().code("CUSTOMER").name("Customer").build()));
        User user = userRepository.save(User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .phone(request.phone())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(role)
                .status(UserStatus.ACTIVE)
                .build());
        customerRepository.save(Customer.builder().user(user).fullName(user.getFullName()).email(user.getEmail()).phone(user.getPhone()).build());
        String token = jwtService.generateToken(UserPrincipal.from(user));
        return new AuthResponse(token, "Bearer", user.getId(), user.getFullName(), role.getCode());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        User user = userRepository.findByEmail(request.username()).orElseThrow();
        String token = jwtService.generateToken(UserPrincipal.from(user));
        return new AuthResponse(token, "Bearer", user.getId(), user.getFullName(), user.getRole().getCode());
    }
}
