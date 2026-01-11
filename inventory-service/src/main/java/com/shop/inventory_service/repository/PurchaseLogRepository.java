package com.shop.inventory_service.repository;

import com.shop.inventory_service.entity.PurchaseLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PurchaseLogRepository extends JpaRepository<PurchaseLog,Long> {
    /**
     * Check if event already processed (idempotency check)
     * WHY?: If Kafka consumer crashes and restarts, it might reprocess messages
     * By checking eventId, we ensure each purchase is processed exactly once
     */
    Optional<PurchaseLog> findByEventId(String eventId);

    boolean existsByEventId(String eventId);
}
