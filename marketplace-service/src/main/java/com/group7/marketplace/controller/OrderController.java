/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.controller;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.group7.marketplace.model.CustomerOrder;
import com.group7.marketplace.model.OrderStatusRequest;
import com.group7.marketplace.model.OrderUpdateRequest;
import com.group7.marketplace.service.OrderService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** REST API for orders. */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

	@Autowired
	private OrderService orderService;

	/** GET /api/orders: every order, newest first. */
	@GetMapping
	public Flux<CustomerOrder> getAll() {
		return orderService.getAll();
	}

	/** GET /api/orders/{id}: one order, or 404. */
	@GetMapping("/{id}")
	public Mono<CustomerOrder> getById(@PathVariable("id") Integer id) {
		return orderService.getById(id);
	}

	/** GET /api/orders/customer/{customerId}: one customer's orders, newest first, or 404. */
	@GetMapping("/customer/{customerId}")
	public Flux<CustomerOrder> getByCustomer(@PathVariable("customerId") Integer customerId) {
		return orderService.getByCustomer(customerId);
	}

	/** POST /api/orders: places an order. 201, 400, or 409 if a product can't be ordered. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<CustomerOrder> placeOrder(@Valid @RequestBody CustomerOrder order) {
		return orderService.placeOrder(order);
	}

	/** PUT /api/orders/{id}: changes the shipping address. 200, 400, 404, or 409 past PROCESSING. */
	@PutMapping("/{id}")
	public Mono<CustomerOrder> updateShippingAddress(@PathVariable("id") Integer id,
			@Valid @RequestBody OrderUpdateRequest request) {
		return orderService.updateShippingAddress(id, request);
	}

	/** PATCH /api/orders/{id}/status: moves the order one step forward. 200, 400, 404 or 409. */
	@PatchMapping("/{id}/status")
	public Mono<CustomerOrder> updateStatus(@PathVariable("id") Integer id,
			@Valid @RequestBody OrderStatusRequest request) {
		return orderService.updateStatus(id, request);
	}

	/** PATCH /api/orders/{id}/cancel: cancels the order and restocks. 200, 404, or 409 past PROCESSING. */
	@PatchMapping("/{id}/cancel")
	public Mono<CustomerOrder> cancel(@PathVariable("id") Integer id) {
		return orderService.cancel(id);
	}

	/** DELETE /api/orders/{id}: 204, 404, or 409 unless the order is CANCELLED or DELIVERED. */
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable("id") Integer id) {
		return orderService.delete(id);
	}
}
