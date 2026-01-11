package com.shop.inventory_service.consumer;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.inventory_service.dto.PurchaseEvent;
import com.shop.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.retry.annotation.Backoff;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * Kafka Consumer - Consumes purchase events from Kafka
 *
 * RESPONSIBILITIES:
 * 1. Listen to Kafka topic
 * 2. Deserialize JSON to Java object
 * 3. Process event (update DB, send email)
 * 4. Acknowledge message (commit offset)
 * 5. Handle errors (retry, DLQ)
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseEventConsumer {

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;

    /**
     * Kafka Listener - Listens to purchase topic
     *
     * @RetryableTopic ADVANCED FEATURE:
     * - Automatic retry with exponential backoff
     * - If processing fails, message goes to retry topic
     * - After max attempts, message goes to Dead Letter Topic (DLT)
     *
     * FLOW:
     * 1. Message received from cart-purchase-topic
     * 2. Processing fails → wait 2s → retry from cart-purchase-topic-retry
     * 3. Still fails → wait 4s → retry again
     * 4. Still fails → wait 8s → final retry
     * 5. Still fails → send to cart-purchase-topic-dlt (Dead Letter Topic)
     *
     * WHY RETRY?
     * - Transient errors (network glitch, DB temporarily down)
     * - External service timeout
     * - Race conditions
     *
     * WHY DLT?
     * - Permanent failures (invalid data, business logic errors)
     * - Manual investigation needed
     * - Prevents message loss
     */

    @RetryableTopic(
            attempts = "4",  // Total 4 attempts (1 original + 3 retries)
            backoff = @Backoff(
                    delay = 2000,      // Start with 2 second delay
                    multiplier = 2.0,  // Each retry doubles the delay (2s → 4s → 8s)
                    maxDelay = 10000   // Maximum delay between retries
            ),
            autoCreateTopics = "true",  // Auto-create retry and DLT topics
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
            dltStrategy = DltStrategy.FAIL_ON_ERROR,  // Send to DLT after all retries fail
            include = {Exception.class},  // Retry on any exception
            exclude = {IllegalArgumentException.class}  // Don't retry for validation errors
    )
    @KafkaListener(
            topics = "${kafka.topic.purchase}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )

    public void consumerPurchaseEvent(
            ConsumerRecord<String, PurchaseEvent> record,
            Acknowledgment acknowledgement
    ){
        PurchaseEvent event = record.value();
        log.info("Received purchase event | EventID: {} | ProductID: {} | Quantity: {} | Partition: {} | Offset: {}",
                event.getEventId(),
                event.getProductId(),
                event.getQuantityPurchased(),
                record.partition(),
                record.offset());

        try{

        } catch (Exception e) {
            log.error("❌ Failed to process purchase event | EventID: {} | Error: {}",
                    event.getEventId(), e.getMessage(), e);

            //DON'T ACKNOWLEDGE -let retry mechanism handle it
            throw new RuntimeException("Failed to process purchase: " + e.getMessage(),e);
        }
    }

    /**
     * Dead Letter Queue Listener
     *
     * Listens to DLT for messages that failed all retries
     * These need manual investigation
     */
    @KafkaListener(
            topics = "${kafka.topic.purchase-dlt}",
            groupId = "${spring.kafka.consumer-group-id}-dlt"
    )
    public void handleDltMessage(ConsumerRecord<String,PurchaseEvent> record){
        PurchaseEvent event = record.value();

        log.error("💀 Message sent to DLT (Dead Letter Topic) | EventID: {} | ProductID: {} | Quantity: {}",
                event.getEventId(),
                event.getProductId(),
                event.getQuantityPurchased());

        // In production, you would:
        // 1. Store in separate error table for manual review
        // 2. Send alert to ops team
        // 3. Create ticket in bug tracking system
        // 4. Log to centralized monitoring (Splunk, ELK, etc.)

        System.err.println("\n" + "!".repeat(60));
        System.err.println("💀 DEAD LETTER QUEUE - MANUAL INTERVENTION REQUIRED");
        System.err.println("!".repeat(60));
        System.err.println("EventID: " + event.getEventId());
        System.err.println("ProductID: " + event.getProductId());
        System.err.println("Quantity: " + event.getQuantityPurchased());
        System.err.println("Email: " + event.getCustomerEmail());
        System.err.println("!".repeat(60) + "\n");
    }
}
