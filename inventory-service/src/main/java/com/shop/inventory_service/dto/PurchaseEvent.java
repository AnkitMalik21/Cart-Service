package com.shop.inventory_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseEvent {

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
}
