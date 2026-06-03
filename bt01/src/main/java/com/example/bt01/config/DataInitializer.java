package com.example.bt01.config;

import com.example.bt01.entity.Product;
import com.example.bt01.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final ProductRepository productRepository;

    @Bean
    CommandLineRunner seedProducts() {
        return args -> {
            if (!productRepository.existsBySku("IPHONE15")) {
                productRepository.save(
                        Product.builder()
                                .sku("IPHONE15")
                                .name("iPhone 15")
                                .quantity(100)
                                .price(999.00)
                                .build()
                );
            }
        };
    }
}
