package com.example.karaokepos.service.impl;

import com.example.karaokepos.dto.request.UserRequest;
import com.example.karaokepos.dto.response.UserResponse;
import com.example.karaokepos.entity.User;
import com.example.karaokepos.enums.UserStatus;
import com.example.karaokepos.exception.*;
import com.example.karaokepos.mapper.EntityMapper;
import com.example.karaokepos.repository.*;
import com.example.karaokepos.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityMapper mapper;

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(mapper::toUserResponse).toList();
    }

    @Transactional
    public UserResponse create(UserRequest r) {
        if (userRepository.existsByEmail(r.email())) throw new ConflictException("Email already exists");
        var role = roleRepository.findByCode(r.roleCode()).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        var branch = r.branchId() == null ? null : branchRepository.findById(r.branchId()).orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        User user = userRepository.save(User.builder().fullName(r.fullName()).email(r.email()).phone(r.phone())
                .passwordHash(passwordEncoder.encode(r.password())).role(role).branch(branch).status(UserStatus.ACTIVE).build());
        return mapper.toUserResponse(user);
    }

    @Transactional
    public UserResponse update(Long id, UserRequest r) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setFullName(r.fullName());
        user.setPhone(r.phone());
        user.setRole(roleRepository.findByCode(r.roleCode()).orElseThrow(() -> new ResourceNotFoundException("Role not found")));
        if (r.branchId() != null) user.setBranch(branchRepository.findById(r.branchId()).orElseThrow(() -> new ResourceNotFoundException("Branch not found")));
        return mapper.toUserResponse(userRepository.save(user));
    }
}
