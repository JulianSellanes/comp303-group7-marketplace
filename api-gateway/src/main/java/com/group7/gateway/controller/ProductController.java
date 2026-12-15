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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.group7.gateway.client.ProductClient;
import com.group7.gateway.model.Product;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Product endpoints for React. Each one forwards to marketplace-service through ProductClient.
@RestController
@RequestMapping("/api/products")
public class ProductController {
	private final ProductClient productClient;

	// Spring passes in the ProductClient
	public ProductController(ProductClient productClient) {
		this.productClient = productClient;
	}

	// GET /api/products: every product
	@GetMapping
	public Flux<Product> getAll() {
		return productClient.getAll();
	}

	// GET /api/products/{id}: one product, or 404
	@GetMapping("/{id}")
	public Mono<Product> getById(@PathVariable Integer id) {
		return productClient.getById(id);
	}

	// GET /api/products/seller/{sellerId}: one seller's products
	@GetMapping("/seller/{sellerId}")
	public Flux<Product> getBySeller(@PathVariable Integer sellerId) {
		return productClient.getBySeller(sellerId);
	}

	// GET /api/products/search?name=&category=: both parameters are optional
	@GetMapping("/search")
	public Flux<Product> search(@RequestParam(required = false) String name,
			@RequestParam(required = false) String category) {
		return productClient.search(name, category);
	}

	// POST /api/products: adds a product and answers 201
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Product> create(@RequestBody Product product) {
		return productClient.create(product);
	}

	// PUT /api/products/{id}: updates a product, including its quantity and status
	@PutMapping("/{id}")
	public Mono<Product> update(@PathVariable Integer id, @RequestBody Product product) {
		return productClient.update(id, product);
	}

	// DELETE /api/products/{id}: deletes a product and answers 204
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable Integer id) {
		return productClient.delete(id);
	}
}
