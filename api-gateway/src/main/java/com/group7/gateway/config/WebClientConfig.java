/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

// Creates the WebClient that every client class uses to call marketplace-service
@Configuration
public class WebClientConfig {

	// Builder that can look up service names in Eureka
	@Bean
	@LoadBalanced
	public WebClient.Builder loadBalancedWebClientBuilder() {
		return WebClient.builder();
	}

	// The one WebClient that every client class will share
	@Bean
	public WebClient marketplaceWebClient(WebClient.Builder builder,
			@Value("${marketplace.service.url}") String url,
			@Value("${marketplace.service.username}") String username,
			@Value("${marketplace.service.password}") String password) {
		return builder.baseUrl(url).defaultHeaders(headers -> headers.setBasicAuth(username, password)).build();
	}
}
