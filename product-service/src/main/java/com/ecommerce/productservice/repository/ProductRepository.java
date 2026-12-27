package com.ecommerce.productservice.repository;

import com.ecommerce.productservice.entity.Product;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Modifying
    @Transactional
    @Query("update Product p set p.quantity = p.quantity - :amount where p.id = :id and p.quantity >= :amount")
    int reduceStock(@Param("id") Long id, @Param("amount") int amount);
}
