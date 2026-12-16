/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.group7.gateway.model.Seller;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Calls marketplace-service's /api/sellers endpoints
@Component
public class SellerClient {
	private final WebClient webClient;
	
	// Spring passes in the WebClient bean from WebClientConfig
	public SellerClient(WebClient webClient) {
		this.webClient = webClient;
	}
	
	// Gets every seller
	public Flux<Seller> getAll() {
		return webClient.get().uri("/api/sellers").retrieve().bodyToFlux(Seller.class);
	}
	
	// Gets one seller by ID
	public Mono<Seller> getById(Integer id) {
		return webClient.get().uri("/api/sellers/{id}", id).retrieve().bodyToMono(Seller.class);
	}
	
	// Creates a seller and returns the saved copy
	public Mono<Seller> create(Seller seller) {
		return webClient.post().uri("/api/sellers").bodyValue(seller).retrieve().bodyToMono(Seller.class);
	}
	
	// Replace a seller's details
	public Mono<Seller> update(Integer id, Seller seller) {
		return webClient.put().uri("/api/sellers/{id}", id).bodyValue(seller).retrieve().bodyToMono(Seller.class);
	}
	
	// Delete a seller
	public Mono<Void> delete(Integer id) {
		return webClient.delete().uri("/api/sellers/{id}", id).retrieve().bodyToMono(Void.class);
	}
}
