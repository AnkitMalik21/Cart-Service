package com.shop.inventory_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Purchase Log - Tracks all purchase events
 *
 * PURPOSE:
 * 1. IDEMPOTENCY: eventId is unique - prevents duplicate processing
 * 2. AUDIT TRAIL: Complete history of all purchases
 * 3. DEBUGGING: Can trace any issue back to original event
 */
@Entity
@Table(name = "purchase_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //unique event ID - ensure idempotency
    @Column(name = "event_id",nullable = false,unique = true)
    private String eventId;

    @Column(name = "product_id",nullable = false)
    private Long productId;

    @Column(name = "quantity_purchased",nullable = false)
    private Integer quantityPurchased;

    @Column(name = "customer_email",nullable = false)
    private String customerEmail;

    @Column(name = "initial_stock" ,nullable = false)
    private Integer initialStock;

    @Column(name = "remaining_stock",nullable = false)
    private Integer remainingStock;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "status",nullable = false,length = 50)
    private String status; //SUCCESS,FAILED,INSUFFICIENT_STOCK

    @PrePersist
    protected void onCreate(){
        if(processedAt == null)
            processedAt = LocalDateTime.now();
    }
}
