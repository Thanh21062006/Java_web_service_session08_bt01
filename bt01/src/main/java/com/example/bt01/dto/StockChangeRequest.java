package com.example.bt01.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record StockChangeRequest(
        @NotBlank String sku,
        @Positive Integer quantity
) {
}
