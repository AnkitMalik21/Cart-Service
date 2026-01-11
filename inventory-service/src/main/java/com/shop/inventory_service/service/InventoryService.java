package com.shop.inventory_service.service;

import com.shop.inventory_service.dto.PurchaseConfirmation;
import com.shop.inventory_service.dto.PurchaseEvent;
import com.shop.inventory_service.entity.Product;
import com.shop.inventory_service.entity.PurchaseLog;
import com.shop.inventory_service.repository.ProductRepository;
import com.shop.inventory_service.repository.PurchaseLogRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {
    private final ProductRepository productRepository;
    private final PurchaseLogRepository purchaseLogRepository;
    private final EmailService emailService;

    /**
     * Processes purchase event
     *
     * @Transactional CRITICAL:
     * - If ANY step fails, entire transaction rolls back
     * - Database remains consistent
     * - Prevents partial updates
     *
     * Example: If email fails after DB update, entire transaction rolls back
     *
     * @param event Purchase event from Kafka
     * @return Purchase confirmation
     */
    @Transactional
    public PurchaseConfirmation processPurchase(PurchaseEvent event){
        log.info("Processing purchase | EventId:{} | ProductID: {}",event.getEventId(),event.getProductId());

        // STEP 1: IDEMPOTENCY CHECK
        // Check if this event was already processed
        // WHY? Kafka "at least once" delivery might deliver same message twice

        if(purchaseLogRepository.existsByEventId(event.getEventId())){
            log.warn("⚠️ Duplicate event detected | EventID: {} | Skipping...", event.getEventId());

            //Return existing confirmation from database
            PurchaseLog existingLog = purchaseLogRepository.findByEventId(event.getEventId())
                    .orElseThrow(() -> new RuntimeException("Purchase log not found"));

            return buildConfirmation(existingLog);
        }

        //Step 2 : Fetch product with lock
        //Pessimistic lock prevent race conditions
        Product product = productRepository.findByIdWithLock(event.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + event.getProductId()));

        Integer initialStock = product.getStock();

        log.info("📦 Current stock | ProductID: {} | Name: {} | Stock: {}",
                product.getId(), product.getName(), initialStock);


        //Step 3 : validate stock
        if(product.getStock() < event.getQuantityPurchased()){
            log.error("Insufficient stock | ProductId: {} | Available: {} | Requested: {}",event.getProductId(),product.getStock(),event.getQuantityPurchased());

            // Log failed attempt
            savePurchaseLog(event,initialStock,product.getStock(),"INSUFFICIENT_STOCK");

            throw new IllegalArgumentException(
                    String.format("Insufficient stock.Available: %d,Requested: ",product.getStock(),event.getQuantityPurchased())
            );
        }

        // Step 4 : Update stock
        product.reduceStock(event.getQuantityPurchased());
        productRepository.save(product);

        Integer remainingStock = product.getStock();

        log.info("✅ Stock updated | ProductID: {} | Initial: {} | Purchased: {} | Remaining: {}",
                event.getProductId(), initialStock, event.getQuantityPurchased(), remainingStock);

        //Step 5 : Log purchase (for idempotency and audit)
        PurchaseLog purchaseLog = savePurchaseLog(event,initialStock,remainingStock,"SUCCESS");

        //Step 6 : Send email confirmation
        emailService.sendPurchaseConfirmation(
                event.getCustomerEmail(),
                product.getName(),
                event.getQuantityPurchased(),
                remainingStock
        );

        // step 7 : Build confirmation response
        return buildConfirmation(purchaseLog);
    }

    /**
     * Saves purchase log to database
     *
     * PURPOSE:
     * - Idempotency: eventId is unique
     * - Audit: Complete purchase history
     * - Debugging: Can trace any issue
     */
    private PurchaseLog savePurchaseLog(PurchaseEvent event,
                                        Integer initialStock,
                                        Integer remainingStock,
                                        String status){
        PurchaseLog log = PurchaseLog.builder()
                .eventId(event.getEventId())
                .productId(event.getProductId())
                .quantityPurchased(event.getQuantityPurchased())
                .customerEmail(event.getCustomerEmail())
                .initialStock(initialStock)
                .remainingStock(remainingStock)
                .status(status)
                .build();

        return purchaseLogRepository.save(log);
    }

    //Build purchase confirmation from log

    private PurchaseConfirmation buildConfirmation(PurchaseLog log){
        return PurchaseConfirmation.builder()
                .message("THANK YOU FOR THE PURCHASE")
                .productId(log.getProductId())
                .initialStock(log.getInitialStock())
                .quantityPurchased(log.getQuantityPurchased())
                .remainingStock(log.getRemainingStock())
                .build();
    }
}
