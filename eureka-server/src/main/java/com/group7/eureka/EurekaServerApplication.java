/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Netflix Eureka discovery server (Project 1), with its dashboard at http://localhost:8761.
 * <p>
 * marketplace-service and api-gateway register here. api-gateway then looks up
 * marketplace-service by its name, so no project has another project's host or port in its code.
 * <p>
 * {@code @EnableEurekaServer} turns on:
 * <ul>
 * <li>the service registry, which keeps every registered instance and its heartbeats</li>
 * <li>the REST API under {@code /eureka/}, which clients use to register, send heartbeats
 * (renew) and fetch the registry</li>
 * <li>the web dashboard at {@code /}</li>
 * <li>the eviction task, which removes instances that stopped sending heartbeats</li>
 * </ul>
 * Without it, startup fails with "No qualifying bean of type TransportClientFactories".
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

	/**
	 * Starts the Eureka discovery server on port 8761.
	 */
	public static void main(String[] args) {
		SpringApplication.run(EurekaServerApplication.class, args);
	}

}
