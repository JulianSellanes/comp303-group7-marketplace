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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.group7.marketplace.model.Customer;
import com.group7.marketplace.service.CustomerService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** REST API for customers. */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	@Autowired
	private CustomerService customerService;

	/** GET /api/customers: every customer. */
	@GetMapping
	public Flux<Customer> getAll() {
		return customerService.getAll();
	}

	/** GET /api/customers/{id}: one customer, or 404. */
	@GetMapping("/{id}")
	public Mono<Customer> getById(@PathVariable("id") Integer id) {
		return customerService.getById(id);
	}

	/** POST /api/customers: saves a new customer. 201 or 400. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Customer> create(@Valid @RequestBody Customer customer) {
		return customerService.create(customer);
	}

	/** PUT /api/customers/{id}: replaces a customer's data. 200, 400 or 404. */
	@PutMapping("/{id}")
	public Mono<Customer> update(@PathVariable("id") Integer id, @Valid @RequestBody Customer customer) {
		return customerService.update(id, customer);
	}

	/** DELETE /api/customers/{id}: 204, 404, or 409 if the customer has orders. */
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable("id") Integer id) {
		return customerService.delete(id);
	}
}
