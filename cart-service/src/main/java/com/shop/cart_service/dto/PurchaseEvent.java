package com.shop.cart_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event published to Kafka
 * Contains all information needed by consumer to process purchase
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseEvent {

    //Unique identifier for idempotency - prevents duplicate processing
    @JsonProperty("eventId")
    private String eventId;

    @JsonProperty("productId")
    private Long productId;

    @JsonProperty("quantityPurchased")
    private Integer quantityPurchased;

    @JsonProperty("customerEmail")
    private String customerEmail;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    @JsonProperty("source")
    private String source;

    /**
     * Factory method to create event with auto-generated ID
     */

    public static PurchaseEvent from(PurchaseRequest request){
        return PurchaseEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .productId(request.getProductID())
                .quantityPurchased(request.getQuantity())
                .customerEmail(request.getEmail())
                .timestamp(LocalDateTime.now())
                .source("cart-service")
                .build();
    }
}
