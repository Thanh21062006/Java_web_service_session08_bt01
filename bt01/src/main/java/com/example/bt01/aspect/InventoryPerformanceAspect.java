package com.example.bt01.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class InventoryPerformanceAspect {

    @Around(
            value = "execution(* com.example.bt01.service.impl.InventoryServiceImpl.inspectInventory(..)) && args(username, role)",
            argNames = "joinPoint,username,role"
    )
    public Object measureInspectInventoryExecutionTime(
            ProceedingJoinPoint joinPoint,
            String username,
            String role
    ) throws Throwable {
        long startNanos = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedNanos = System.nanoTime() - startNanos;
            double elapsedMillis = elapsedNanos / 1_000_000.0;
            System.out.printf("inspectInventory executed in %.3f ms%n", elapsedMillis);
        }
    }
}
