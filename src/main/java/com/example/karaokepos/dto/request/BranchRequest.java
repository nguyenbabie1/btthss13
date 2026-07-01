package com.example.karaokepos.dto.request;

import jakarta.validation.constraints.NotBlank;

public record BranchRequest(@NotBlank String name, @NotBlank String address, String phone) {
}
