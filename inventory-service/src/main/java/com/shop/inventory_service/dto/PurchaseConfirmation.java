package com.shop.inventory_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//purchase Confirmation - Response printed after successful processing
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseConfirmation {
    @JsonProperty("message")
    private String message;

    @JsonProperty("productId")
    private Long productId;

    @JsonProperty("initialStock")
    private Integer initialStock;

    @JsonProperty("quantityPurchased")
    private Integer quantityPurchased;

    @JsonProperty("remainingStock")
    private Integer remainingStock;
}
