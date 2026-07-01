package com.example.karaokepos.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record ServiceOrderRequest(@NotNull Long roomSessionId, @NotEmpty List<@Valid Item> items) {
    public record Item(@NotNull Long serviceItemId, @Min(1) int quantity, String note) {
    }
}
