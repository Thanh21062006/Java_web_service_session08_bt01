package com.example.bt01.aspect;

import com.example.bt01.entity.InventoryLog;
import com.example.bt01.repository.InventoryLogRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class InventoryActivityLoggingAspect {

    private final InventoryLogRepository inventoryLogRepository;

    @AfterReturning(
            value = "execution(* com.example.bt01.service.impl.InventoryServiceImpl.stockIn(..)) && args(sku, quantity, username, role)",
            argNames = "sku,quantity,username,role"
    )
    public void logStockIn(String sku, Integer quantity, String username, String role) {
        persistLog(username, "STOCK_IN", "Stock In", quantity);
    }

    @AfterReturning(
            value = "execution(* com.example.bt01.service.impl.InventoryServiceImpl.stockOut(..)) && args(sku, quantity, username, role)",
            argNames = "sku,quantity,username,role"
    )
    public void logStockOut(String sku, Integer quantity, String username, String role) {
        persistLog(username, "STOCK_OUT", "Stock Out", quantity);
    }

    private void persistLog(String username, String action, String actionLabel, Integer quantity) {
        LocalDateTime timestamp = LocalDateTime.now();
        String normalizedUsername = normalize(username);
        String detail = String.format(
                "%s - User: %s performed %s successfully. Quantity changed: %d",
                timestamp,
                normalizedUsername,
                actionLabel,
                quantity
        );

        inventoryLogRepository.save(
                InventoryLog.builder()
                        .timestamp(timestamp)
                        .username(normalizedUsername)
                        .action(action)
                        .detail(detail)
                        .build()
        );
    }

    private String normalize(String value) {
        return value == null ? "unknown" : value.trim();
    }
}
