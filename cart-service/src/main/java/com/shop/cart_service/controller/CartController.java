package com.shop.cart_service.controller;

import com.shop.cart_service.dto.ApiResponse;
import com.shop.cart_service.dto.PurchaseRequest;
import com.shop.cart_service.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API for cart operations
 *
 * Exposes endpoints for clients to interact with cart
 */

@Slf4j
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;


    @PostMapping("purchase")
    public ResponseEntity<ApiResponse> purchase(@Valid @RequestBody PurchaseRequest request){
        log.info("Received purchase request | ProductId: {} | Quantity: {}",request.getProductID(),request.getQuantity());
        ApiResponse response = cartService.processPurchase(request);

        HttpStatus status = response.getSuccess() ? HttpStatus.ACCEPTED : HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health(){
        return ResponseEntity.ok("Cart Service is running");
    }
}
