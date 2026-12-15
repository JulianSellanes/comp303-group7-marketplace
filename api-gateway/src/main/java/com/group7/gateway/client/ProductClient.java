/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.client;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.group7.gateway.model.Product;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Calls marketplace-service's /api/products endpoints
@Component
public class ProductClient {
	private final WebClient webClient;

	// Spring passes in the WebClient bean from WebClientConfig
	public ProductClient(WebClient webClient) {
		this.webClient = webClient;
	}

	// Gets every product
	public Flux<Product> getAll() {
		return webClient.get().uri("/api/products").retrieve().bodyToFlux(Product.class);
	}

	// Gets one product by ID
	public Mono<Product> getById(Integer id) {
		return webClient.get().uri("/api/products/{id}", id).retrieve().bodyToMono(Product.class);
	}

	// Gets the products of one seller
	public Flux<Product> getBySeller(Integer sellerId) {
		return webClient.get().uri("/api/products/seller/{sellerId}", sellerId).retrieve().bodyToFlux(Product.class);
	}

	// Searches by name and/or category. Only the parameters that were given are sent on.
	public Flux<Product> search(String name, String category) {
		return webClient.get()
				.uri(uriBuilder -> uriBuilder.path("/api/products/search")
						.queryParamIfPresent("name", Optional.ofNullable(name))
						.queryParamIfPresent("category", Optional.ofNullable(category))
						.build())
				.retrieve().bodyToFlux(Product.class);
	}

	// Creates a product and returns the saved copy
	public Mono<Product> create(Product product) {
		return webClient.post().uri("/api/products").bodyValue(product).retrieve().bodyToMono(Product.class);
	}

	// Replaces a product's details
	public Mono<Product> update(Integer id, Product product) {
		return webClient.put().uri("/api/products/{id}", id).bodyValue(product).retrieve().bodyToMono(Product.class);
	}

	// Deletes a product
	public Mono<Void> delete(Integer id) {
		return webClient.delete().uri("/api/products/{id}", id).retrieve().bodyToMono(Void.class);
	}
}
