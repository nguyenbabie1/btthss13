package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.*;

public record UserRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        String phone,
        @NotBlank String password,
        @NotBlank String roleCode,
        Long branchId
) {
}
