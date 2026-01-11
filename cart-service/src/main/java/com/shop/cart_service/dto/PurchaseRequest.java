package com.shop.cart_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO received from client
 * Validates incoming purchase requests
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseRequest {

    @NotNull(message = "Product ID cannot be null")
    @Positive(message = "Product Id must be positive")
    @JsonProperty("productId")
    private Long productID;


    @NotNull(message = "Quantity cannot be null")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 100 ,message = "Quantity cannot exceed 100")
    private Integer quantity;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    @JsonProperty("email")
    private String email;


}
