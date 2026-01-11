package com.shop.cart_service.service;

import com.shop.cart_service.dto.ApiResponse;
import com.shop.cart_service.dto.PurchaseEvent;
import com.shop.cart_service.dto.PurchaseRequest;
import com.shop.cart_service.producer.PurchaseEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Cart Service - Business logic for cart operations
 *
 * RESPONSIBILITY: Orchestrate purchase flow
 * - Validate request
 * - Create event
 * - Publish to Kafka
 * - Return response to client
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final PurchaseEventProducer purchaseEventProducer;

    /**
     * Processes purchase request
     *
     * NOTE: We DON'T update database here!
     * WHY? Event-driven architecture separates concerns:
     * - Producer (cart-service): Publishes events
     * - Consumer (inventory-service): Updates database
     *
     * This provides:
     * - Loose coupling
     * - Scalability
     * - Fault tolerance
     *
     * @param request Purchase request from client
     * @return API response with event details
     */

    public ApiResponse processPurchase(PurchaseRequest request){
        log.info("Processing purchase request | ProductId: {}, Quantity: {} | Email: {}",request.getProductID(),request.getQuantity(),request.getEmail());

        try {
            //Create event from request(includes auto generated eventId)
            PurchaseEvent event = PurchaseEvent.from(request);

            //Publish to Kafka (async operation)
            purchaseEventProducer.publishPurchaseEvent(event);

            // Return immediate response to client (don't wait for Kafka confirmation)
            // Client will receive confirmation later via email
            return ApiResponse.builder()
                    .success(true)
                    .message("Purchase request accepted.You will receive confirmation via email shortly.")
                    .eventId(event.getEventId())
                    .timestamp(LocalDateTime.now())
                    .data(event)
                    .build();
        } catch (Exception e) {
            log.error("❌ Failed to process purchase | Error: {}",e.getMessage());

            return ApiResponse.builder()
                    .success(false)
                    .message("Failed to process purchase: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build();
        }
    }
}
