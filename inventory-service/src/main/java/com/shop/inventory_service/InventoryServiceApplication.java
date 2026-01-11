package com.shop.inventory_service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Inventory Service - Kafka Consumer Application
 *
 * RESPONSIBILITIES:
 * 1. Consume purchase events from Kafka
 * 2. Update product stock in PostgreSQL
 * 3. Send email confirmations
 * 4. Handle errors and retries
 */

@SpringBootApplication
@EnableKafka
public class InventoryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryServiceApplication.class, args);
		System.out.println("Inventory Service Started on port 8082");
	}

	/**
	 * ObjectMapper for JSON serialization
	 * Configured to handle LocalDateTime
	 */

	@Bean
	public ObjectMapper objectMapper(){
		ObjectMapper mapper = new ObjectMapper();
		mapper.registerModule(new JavaTimeModule());
		return mapper;
	}
}
