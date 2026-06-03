package com.example.bt01.dto;

import java.math.BigDecimal;

public record InventorySummaryResponse(
        Long totalQuantity,
        BigDecimal totalValue
) {
}
