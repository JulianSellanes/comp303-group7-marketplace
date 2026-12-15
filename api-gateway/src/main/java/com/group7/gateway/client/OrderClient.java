/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.group7.gateway.model.CustomerOrder;
import com.group7.gateway.model.OrderStatusRequest;
import com.group7.gateway.model.OrderUpdateRequest;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Calls marketplace-service's /api/orders endpoints
@Component
public class OrderClient {
	private final WebClient webClient;

	// Spring passes in the WebClient bean from WebClientConfig
	public OrderClient(WebClient webClient) {
		this.webClient = webClient;
	}

	// Gets every order, newest first
	public Flux<CustomerOrder> getAll() {
		return webClient.get().uri("/api/orders").retrieve().bodyToFlux(CustomerOrder.class);
	}

	// Gets one order by ID
	public Mono<CustomerOrder> getById(Integer id) {
		return webClient.get().uri("/api/orders/{id}", id).retrieve().bodyToMono(CustomerOrder.class);
	}

	// Gets one customer's order history, newest first
	public Flux<CustomerOrder> getByCustomer(Integer customerId) {
		return webClient.get().uri("/api/orders/customer/{customerId}", customerId)
				.retrieve().bodyToFlux(CustomerOrder.class);
	}

	// Places an order. marketplace-service works out the totals and takes the stock.
	public Mono<CustomerOrder> placeOrder(CustomerOrder order) {
		return webClient.post().uri("/api/orders").bodyValue(order).retrieve().bodyToMono(CustomerOrder.class);
	}

	// Changes an order's shipping address
	public Mono<CustomerOrder> updateShippingAddress(Integer id, OrderUpdateRequest request) {
		return webClient.put().uri("/api/orders/{id}", id).bodyValue(request)
				.retrieve().bodyToMono(CustomerOrder.class);
	}

	// Moves an order to its next status
	public Mono<CustomerOrder> updateStatus(Integer id, OrderStatusRequest request) {
		return webClient.patch().uri("/api/orders/{id}/status", id).bodyValue(request)
				.retrieve().bodyToMono(CustomerOrder.class);
	}

	// Cancels an order. marketplace-service puts the stock back.
	public Mono<CustomerOrder> cancel(Integer id) {
		return webClient.patch().uri("/api/orders/{id}/cancel", id).retrieve().bodyToMono(CustomerOrder.class);
	}

	// Deletes a CANCELLED or DELIVERED order
	public Mono<Void> delete(Integer id) {
		return webClient.delete().uri("/api/orders/{id}", id).retrieve().bodyToMono(Void.class);
	}
}
