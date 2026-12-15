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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.group7.gateway.client.CustomerClient;
import com.group7.gateway.model.Customer;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Customer endpoints for React. Each one forwards to marketplace-service through CustomerClient.
@RestController
@RequestMapping("/api/customers")
public class CustomerController {
	private final CustomerClient customerClient;

	// Spring passes in the CustomerClient
	public CustomerController(CustomerClient customerClient) {
		this.customerClient = customerClient;
	}

	// GET /api/customers: every customer
	@GetMapping
	public Flux<Customer> getAll() {
		return customerClient.getAll();
	}

	// GET /api/customers/{id}: one customer, or 404
	@GetMapping("/{id}")
	public Mono<Customer> getById(@PathVariable Integer id) {
		return customerClient.getById(id);
	}

	// POST /api/customers: registers a customer and answers 201
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Customer> create(@RequestBody Customer customer) {
		return customerClient.create(customer);
	}

	// PUT /api/customers/{id}: updates a customer's profile
	@PutMapping("/{id}")
	public Mono<Customer> update(@PathVariable Integer id, @RequestBody Customer customer) {
		return customerClient.update(id, customer);
	}

	// DELETE /api/customers/{id}: deletes a customer and answers 204
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable Integer id) {
		return customerClient.delete(id);
	}
}
