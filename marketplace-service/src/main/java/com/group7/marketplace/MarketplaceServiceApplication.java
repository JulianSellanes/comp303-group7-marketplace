/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Marketplace service (Microservice 1): the REST API and the Thymeleaf pages for sellers, products, customers and orders. */
@SpringBootApplication
public class MarketplaceServiceApplication {

	/** Starts the marketplace service on port 8081. */
	public static void main(String[] args) {
		SpringApplication.run(MarketplaceServiceApplication.class, args);
	}

}
