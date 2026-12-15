/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.group7.gateway.model.Customer;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Calls marketplace-service's /api/customers endpoints
@Component
public class CustomerClient {
	private final WebClient webClient;

	// Spring passes in the WebClient bean from WebClientConfig
	public CustomerClient(WebClient webClient) {
		this.webClient = webClient;
	}

	// Gets every customer
	public Flux<Customer> getAll() {
		return webClient.get().uri("/api/customers").retrieve().bodyToFlux(Customer.class);
	}

	// Gets one customer by ID
	public Mono<Customer> getById(Integer id) {
		return webClient.get().uri("/api/customers/{id}", id).retrieve().bodyToMono(Customer.class);
	}

	// Registers a customer and returns the saved copy
	public Mono<Customer> create(Customer customer) {
		return webClient.post().uri("/api/customers").bodyValue(customer).retrieve().bodyToMono(Customer.class);
	}

	// Replaces a customer's details
	public Mono<Customer> update(Integer id, Customer customer) {
		return webClient.put().uri("/api/customers/{id}", id).bodyValue(customer).retrieve().bodyToMono(Customer.class);
	}

	// Deletes a customer
	public Mono<Void> delete(Integer id) {
		return webClient.delete().uri("/api/customers/{id}", id).retrieve().bodyToMono(Void.class);
	}
}
