package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.*;

public record CustomerRequest(@NotBlank String fullName, @NotBlank String phone, @Email String email) {
}
