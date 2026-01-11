package com.shop.inventory_service.config;


import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    @Value("${kafka.topic.purchase-retry}")
    private String retryTopic;

    @Value("${kafka.topic.purchase-dlt}")
    private String dltTopic;

    /**
     * Consumer Factory - Creates Kafka consumers
     *
     * KEY CONFIGURATIONS:
     * - ERROR HANDLING DESERIALIZER: Wraps actual deserializer to catch errors
     * - TRUSTED PACKAGES: Security - only deserialize from trusted packages
     * - ISOLATION LEVEL: read_committed ensures exactly-once semantics
     */

    @Bean
    public ConsumerFactory<String,Object> consumerFactory(){
        Map<String,Object> config = new HashMap<>();

        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG,groupId);

        // Deserializers with error handling
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,ErrorHandlingDeserializer.class);

        config.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
        config.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);

        //Json Deserializer configuaration
        config.put(JsonDeserializer.TRUSTED_PACKAGES,"*");
        config.put(JsonDeserializer.TYPE_MAPPINGS,"purchaseEvent:com.shop.inventory.dto.PurchaseEvent");
        config.put(JsonDeserializer.VALUE_DEFAULT_TYPE,"com.shop.inventory.dto.PurchaseEvent");

        config.put(JsonDeserializer.USE_TYPE_INFO_HEADERS,false);

        //AUTO OFFSET RESET: Start from beginning if no offset exists
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,"earliest");

        //Disable auto commit : we will commit manually after successful processing
        config.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG,"read_committed");

        //Session timeout configuration
        config.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG,30000);
        config.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG,10000);

        //Max records per poll
        config.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG,10);

        return new DefaultKafkaConsumerFactory<>(config);
    }

    /**
     * Kafka Listener Container Factory
     *
     * CONCURRENCY: Number of consumer threads (should match partition count)
     * ACK MODE: MANUAL - we control when offset is committed
     */

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String,Object> kafkaListenerContainerFactory(){
        ConcurrentKafkaListenerContainerFactory<String,Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());

        //CONCURRENCY: 3 THREADS = CAN PROCESS 3 MESSAGE IN PARALLEL
        factory.setConcurrency(3);

        //MANUAL ACK: We decide when to commit offset
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);

        //Poll timeout: how long to wait for messages
        factory.getContainerProperties().setPollTimeout(3000);

        return factory;
    }

    // failed message go here for retry

    @Bean
    public NewTopic retryTopic(){
        return TopicBuilder.name(retryTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    //Dead Letter Topic - Message that failed all retries

    @Bean
    public NewTopic dltTopics(){
        return TopicBuilder.name(dltTopic)
                .partitions(1)//dlt doesn't need multiple partitions
                .replicas(1)
                .build();
    }
}
