package com.shop.cart_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka Producer Configuration
 * Configures how messages are sent to Kafka
 */
@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${kafka.topic.purchase}")
    private String purchaseTopic;

    /**
     * Producer Factory - Creates Kafka producers with specified configuration
     *
     * KEY CONFIGURATIONS:
     * - IDEMPOTENCE: Prevents duplicate messages even if producer retries
     * - ACKS: Waits for all replicas to acknowledge (ensures durability)
     * - RETRIES: Automatically retries failed sends
     * - TRANSACTIONAL_ID: Enables exactly-once semantics
     */

    @Bean
    public ProducerFactory<String,Object> producerFactory(){
        Map<String,Object> config = new HashMap<>();

        //Kafka broker address
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,bootstrapServers);

        //Serializers: Convert Java Object to bytes for transmission
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        // IDEMPOTENCY: Kafka assign sequence numbers to detect duplicates
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG,true);

        //ACKNOWLEDGEMENT: Wait for all in-sync replicas
        /**
         Producer → Kafka
         Producer sends message to Leader broker
         Leader writes message to disk
         Leader sends message to Follower replicas
         Followers store message
         Kafka sends ACK (based on acks)
         */

        config.put(ProducerConfig.ACKS_CONFIG,"all");

        //Retries: HOW MANY TIMES TO RETRY IF SEND FAILS
        config.put(ProducerConfig.RETRIES_CONFIG,3);

        // MAX IN-FLIGHT REQUESTS: How many unacknowledged requests allowed
        // Must be ≤ 5 for idempotence to work
        config.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION,5);

        // Transactional id : Required for exactly-once semantics
        config.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG,"cart-tx-");

        //COMPRESSION: Reduces bandwidth usage
        config.put(ProducerConfig.COMPRESSION_TYPE_CONFIG,"snappy");

        //JSON Serializer configuration
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS,false);

        return new DefaultKafkaProducerFactory<>(config);
    }

    /**
     * KafkaTemplate - High-level API for sending messages
     * Abstracts away low-level producer details
     */
    @Bean
    public KafkaTemplate<String,Object> kafkaTemplate(){
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * Topic Configuration - Auto-creates topic if not exists
     *
     * PARTITIONS: Enables parallel processing (3 partitions = 3 consumers can process simultaneously)
     * REPLICAS: Data redundancy (2 replicas = data copied to 2 brokers for fault tolerance)
     *
     * Note: In production, topics should be created manually by Kafka admins
     */
    @Bean
    public NewTopic purchaseTopic(){
        return TopicBuilder.name(purchaseTopic)
                .partitions(3) //Allows 3 concurrent consumers for scalability
                .replicas(1)    // In production, use 2-3 replicas for high availability
                .config("retention.ms","604800000") //Retain message for 7 days
                .config("compression.type","snappy")
                .build();
    }
}
