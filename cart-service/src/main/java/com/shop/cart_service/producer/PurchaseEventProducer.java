package com.shop.cart_service.producer;

import com.shop.cart_service.dto.PurchaseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;


/**
 * Kafka Producer - Publishes purchase events to Kafka
 *
 * WHY ASYNC?: Kafka sends are non-blocking for better performance
 * If we used sync, REST API would wait for Kafka confirmation (slow)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseEventProducer {

    private final KafkaTemplate<String,Object> kafkaTemplate;

    @Value("${kafka.topic.purchase}")
    private String purchaseTopic;

    /**
     * Publishes purchase event to Kafka
     * FLOW:
     * 1. Send message to Kafka (async)
     * 2. Kafka serializes to JSON
     * 3. Kafka assigns to partition based on key
     * 4. Kafka replicates to other brokers
     * 5. Callback executed when done
     *
     * @param event Purchase event to publish
     * @return CompletableFuture for async handling
     */

    public CompletableFuture<SendResult<String, Object>> publishPurchaseEvent(PurchaseEvent event){
        log.info("Publishing purchase event to kafka | EventID : {} | ProductID: {} | Quantity: {}",
                event.getEventId(),event.getProductId(),event.getQuantityPurchased());

        //Key = productId (ensure all events for same product go to same partition for ordering )
        String key = String.valueOf(event.getProductId());

        //Send to Kafka and get CompletableFuture
        CompletableFuture<SendResult<String,Object>> future = kafkaTemplate.send(purchaseTopic,key,event);

        //success callback
        future.whenComplete((result,ex) ->{
            if(ex == null){
                log.info("Event published successfully | EventID: {} | Topic: {} | Partition: {} | Offset:{}",
                        event.getEventId(),
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }else{
                log.error("❌ Failed to publish event | EventID: {} | Error: {}",
                        event.getEventId(), ex.getMessage(), ex);
            }
        });
        return future;
    }


}
