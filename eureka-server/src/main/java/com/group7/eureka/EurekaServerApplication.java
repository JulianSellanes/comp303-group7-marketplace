/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/** Eureka discovery server (Project 1), with its dashboard at http://localhost:8761. */
@SpringBootApplication
// Turns on the registry, its REST API under /eureka/ and the dashboard
@EnableEurekaServer
public class EurekaServerApplication {

	/** Starts the Eureka discovery server on port 8761. */
	public static void main(String[] args) {
		SpringApplication.run(EurekaServerApplication.class, args);
	}

}
