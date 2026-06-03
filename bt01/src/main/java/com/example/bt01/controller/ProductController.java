package com.example.bt01.controller;

import com.example.bt01.dto.InventorySummaryResponse;
import com.example.bt01.dto.MessageResponse;
import com.example.bt01.dto.StockChangeRequest;
import com.example.bt01.dto.StockOperationResponse;
import com.example.bt01.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final InventoryService inventoryService;

    @PostMapping("/stock-in")
    public ResponseEntity<StockOperationResponse> stockIn(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockChangeRequest request
    ) {
        inventoryService.stockIn(request.sku(), request.quantity(), username, role);
        return ResponseEntity.ok(
                new StockOperationResponse(
                        request.sku(),
                        request.quantity(),
                        "Stock in completed successfully"
                )
        );
    }

    @PostMapping("/stock-out")
    public ResponseEntity<StockOperationResponse> stockOut(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockChangeRequest request
    ) {
        inventoryService.stockOut(request.sku(), request.quantity(), username, role);
        return ResponseEntity.ok(
                new StockOperationResponse(
                        request.sku(),
                        request.quantity(),
                        "Stock out completed successfully"
                )
        );
    }

    @GetMapping("/inspect")
    public ResponseEntity<InventorySummaryResponse> inspectInventory(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {
        return ResponseEntity.ok(inventoryService.inspectInventory(username, role));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteProduct(
            @PathVariable Long id,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {
        inventoryService.deleteProduct(id, username, role);
        return ResponseEntity.ok(new MessageResponse("Product deleted successfully"));
    }
}
