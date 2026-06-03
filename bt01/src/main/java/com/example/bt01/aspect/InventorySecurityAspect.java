package com.example.bt01.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class InventorySecurityAspect {

    @Before(
            value = "execution(* com.example.bt01.service.impl.InventoryServiceImpl.deleteProduct(..)) && args(id, username, role)",
            argNames = "id,username,role"
    )
    public void guardDeleteProduct(Long id, String username, String role) {
        if (!"ADMIN".equalsIgnoreCase(normalize(role))) {
            throw new SecurityException("Only ADMIN users can delete products");
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
