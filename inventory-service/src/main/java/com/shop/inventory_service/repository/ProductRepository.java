package com.shop.inventory_service.repository;

import com.shop.inventory_service.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Product - repository -> Database operation for products
@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {
    /**
     * Find product with pessimistic write lock
     *
     * PESSIMISTIC LOCK: Prevents concurrent updates
     * - When one transaction locks a row, others must wait
     * - Ensures stock cannot be oversold
     * - Critical for inventory management
     *
     * Example scenario without lock:
     * Thread 1: Reads stock = 5
     * Thread 2: Reads stock = 5 (before Thread 1 updates)
     * Thread 1: Updates stock = 3 (sold 2)
     * Thread 2: Updates stock = 3 (sold 2)
     * Result: Stock = 3, but actually sold 4! ❌
     *
     * With pessimistic lock:
     * Thread 1: Locks row, reads stock = 5
     * Thread 2: Waits...
     * Thread 1: Updates stock = 3, releases lock
     * Thread 2: Reads stock = 3
     * Thread 2: Updates stock = 1
     * Result: Stock = 1, sold 4 ✅
     */

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdWithLock(@Param("id") Long id);


}
