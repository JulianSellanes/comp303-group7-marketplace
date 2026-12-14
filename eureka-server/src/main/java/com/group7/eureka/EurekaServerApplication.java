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
