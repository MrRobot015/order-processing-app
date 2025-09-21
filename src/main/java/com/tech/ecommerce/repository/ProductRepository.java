package com.tech.ecommerce.repository;

import com.tech.ecommerce.core.Product;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByIdWithLock(@NotNull(message = "Product ID is required") Long productId);
}
