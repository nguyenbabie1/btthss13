package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @NotBlank String phone,
        @Size(min = 6) String password
) {
}
