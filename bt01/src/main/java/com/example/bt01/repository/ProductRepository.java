package com.example.bt01.repository;

import com.example.bt01.entity.Product;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("update Product p set p.quantity = p.quantity + :quantity where p.sku = :sku")
    int increaseQuantity(@Param("sku") String sku, @Param("quantity") int quantity);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("""
            update Product p
               set p.quantity = p.quantity - :quantity
             where p.sku = :sku
               and p.quantity >= :quantity
            """)
    int decreaseQuantity(@Param("sku") String sku, @Param("quantity") int quantity);

    @Query("select coalesce(sum(p.quantity), 0) from Product p")
    Long calculateTotalQuantity();

    @Query("select coalesce(sum(p.quantity * p.price), 0.0) from Product p")
    Double calculateTotalValue();
}
