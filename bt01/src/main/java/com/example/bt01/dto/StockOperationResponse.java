package com.example.bt01.dto;

public record StockOperationResponse(
        String sku,
        Integer quantityChanged,
        String message
) {
}
