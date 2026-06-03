package com.example.bt01;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bt01.entity.InventoryLog;
import com.example.bt01.entity.Product;
import com.example.bt01.repository.InventoryLogRepository;
import com.example.bt01.repository.ProductRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class ProductApiIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryLogRepository inventoryLogRepository;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @BeforeEach
    void setUp() {
        inventoryLogRepository.deleteAll();
        productRepository.deleteAll();
        productRepository.save(
                Product.builder()
                        .sku("IPHONE15")
                        .name("iPhone 15")
                        .quantity(10)
                        .price(100.0)
                        .build()
        );
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void stockInUpdatesQuantityAndCreatesLog() throws Exception {
        mockMvc.perform(post("/api/products/stock-in")
                        .header("X-User", "alice")
                        .header("X-Role", "STAFF")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"IPHONE15","quantity":5}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("IPHONE15"))
                .andExpect(jsonPath("$.quantityChanged").value(5));

        Product product = productRepository.findBySku("IPHONE15").orElseThrow();
        assertThat(product.getQuantity()).isEqualTo(15);

        List<InventoryLog> logs = inventoryLogRepository.findAll();
        assertThat(logs).hasSize(1);
        assertThat(logs.getFirst().getAction()).isEqualTo("STOCK_IN");
    }

    @Test
    void stockOutRejectsWhenQuantityIsInsufficient() throws Exception {
        mockMvc.perform(post("/api/products/stock-out")
                        .header("X-User", "alice")
                        .header("X-Role", "STAFF")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"IPHONE15","quantity":50}
                                """))
                .andExpect(status().isConflict());

        Product product = productRepository.findBySku("IPHONE15").orElseThrow();
        assertThat(product.getQuantity()).isEqualTo(10);
        assertThat(inventoryLogRepository.count()).isZero();
    }

    @Test
    void deleteProductIsBlockedForStaff() throws Exception {
        Long id = productRepository.findBySku("IPHONE15").orElseThrow().getId();

        mockMvc.perform(delete("/api/products/{id}", id)
                        .header("X-User", "bob")
                        .header("X-Role", "STAFF"))
                .andExpect(status().isForbidden());

        assertThat(productRepository.existsById(id)).isTrue();
    }

    @Test
    void inspectInventoryReturnsAggregates() throws Exception {
        mockMvc.perform(get("/api/products/inspect")
                        .header("X-User", "alice")
                        .header("X-Role", "STAFF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalQuantity").value(10))
                .andExpect(jsonPath("$.totalValue").value(1000.00));
    }
}
