package com.example.bt01.service;

import com.example.bt01.dto.InventorySummaryResponse;

public interface InventoryService {

    void stockIn(String sku, Integer quantity, String username, String role);

    void stockOut(String sku, Integer quantity, String username, String role);

    InventorySummaryResponse inspectInventory(String username, String role);

    void deleteProduct(Long id, String username, String role);
}
