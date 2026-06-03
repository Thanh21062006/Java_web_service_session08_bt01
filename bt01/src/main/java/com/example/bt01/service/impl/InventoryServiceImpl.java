package com.example.bt01.service.impl;

import com.example.bt01.dto.InventorySummaryResponse;
import com.example.bt01.exception.InsufficientStockException;
import com.example.bt01.exception.ProductNotFoundException;
import com.example.bt01.repository.ProductRepository;
import com.example.bt01.service.InventoryService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public void stockIn(String sku, Integer quantity, String username, String role) {
        String normalizedSku = normalizeSku(sku);
        int affectedRows = productRepository.increaseQuantity(normalizedSku, quantity);
        if (affectedRows == 0) {
            throw new ProductNotFoundException("Product with sku " + normalizedSku + " not found");
        }
    }

    @Override
    @Transactional
    public void stockOut(String sku, Integer quantity, String username, String role) {
        String normalizedSku = normalizeSku(sku);
        int affectedRows = productRepository.decreaseQuantity(normalizedSku, quantity);
        if (affectedRows == 0) {
            if (!productRepository.existsBySku(normalizedSku)) {
                throw new ProductNotFoundException("Product with sku " + normalizedSku + " not found");
            }
            throw new InsufficientStockException(
                    "Insufficient stock for sku " + normalizedSku + " to subtract " + quantity
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public InventorySummaryResponse inspectInventory(String username, String role) {
        Long totalQuantity = productRepository.calculateTotalQuantity();
        Double totalValue = productRepository.calculateTotalValue();
        BigDecimal normalizedTotalValue = BigDecimal.valueOf(totalValue == null ? 0.0 : totalValue)
                .setScale(2, RoundingMode.HALF_UP);
        return new InventorySummaryResponse(totalQuantity == null ? 0L : totalQuantity, normalizedTotalValue);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id, String username, String role) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("Product with id " + id + " not found");
        }
        productRepository.deleteById(id);
    }

    private String normalizeSku(String sku) {
        return sku == null ? null : sku.trim();
    }
}
