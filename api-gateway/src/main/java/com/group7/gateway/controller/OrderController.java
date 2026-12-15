/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.group7.gateway.client.OrderClient;
import com.group7.gateway.model.CustomerOrder;
import com.group7.gateway.model.OrderStatusRequest;
import com.group7.gateway.model.OrderUpdateRequest;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Order endpoints for React. Each one forwards to marketplace-service through OrderClient.
@RestController
@RequestMapping("/api/orders")
public class OrderController {
	private final OrderClient orderClient;

	// Spring passes in the OrderClient
	public OrderController(OrderClient orderClient) {
		this.orderClient = orderClient;
	}

	// GET /api/orders: every order, newest first
	@GetMapping
	public Flux<CustomerOrder> getAll() {
		return orderClient.getAll();
	}

	// GET /api/orders/{id}: one order, or 404
	@GetMapping("/{id}")
	public Mono<CustomerOrder> getById(@PathVariable Integer id) {
		return orderClient.getById(id);
	}

	// GET /api/orders/customer/{customerId}: one customer's order history
	@GetMapping("/customer/{customerId}")
	public Flux<CustomerOrder> getByCustomer(@PathVariable Integer customerId) {
		return orderClient.getByCustomer(customerId);
	}

	// POST /api/orders: places an order and answers 201 (409 when stock is too low)
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<CustomerOrder> placeOrder(@RequestBody CustomerOrder order) {
		return orderClient.placeOrder(order);
	}

	// PUT /api/orders/{id}: changes the shipping address
	@PutMapping("/{id}")
	public Mono<CustomerOrder> updateShippingAddress(@PathVariable Integer id,
			@RequestBody OrderUpdateRequest request) {
		return orderClient.updateShippingAddress(id, request);
	}

	// PATCH /api/orders/{id}/status: moves the order one step forward
	@PatchMapping("/{id}/status")
	public Mono<CustomerOrder> updateStatus(@PathVariable Integer id, @RequestBody OrderStatusRequest request) {
		return orderClient.updateStatus(id, request);
	}

	// PATCH /api/orders/{id}/cancel: cancels a PLACED or PROCESSING order
	@PatchMapping("/{id}/cancel")
	public Mono<CustomerOrder> cancel(@PathVariable Integer id) {
		return orderClient.cancel(id);
	}

	// DELETE /api/orders/{id}: deletes a CANCELLED or DELIVERED order and answers 204
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable Integer id) {
		return orderClient.delete(id);
	}
}
