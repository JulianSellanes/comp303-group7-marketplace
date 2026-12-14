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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.group7.marketplace.model.Product;
import com.group7.marketplace.service.ProductService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** REST API for products, including the search. */
@RestController
@RequestMapping("/api/products")
public class ProductController {

	@Autowired
	private ProductService productService;

	/** GET /api/products: every product. */
	@GetMapping
	public Flux<Product> getAll() {
		return productService.getAll();
	}

	/** GET /api/products/{id}: one product, or 404. */
	@GetMapping("/{id}")
	public Mono<Product> getById(@PathVariable("id") Integer id) {
		return productService.getById(id);
	}

	/** GET /api/products/seller/{sellerId}: one seller's products, or 404. */
	@GetMapping("/seller/{sellerId}")
	public Flux<Product> getBySeller(@PathVariable("sellerId") Integer sellerId) {
		return productService.getBySeller(sellerId);
	}

	/** GET /api/products/search: by name, category or both. Both parameters are optional. */
	@GetMapping("/search")
	public Flux<Product> search(@RequestParam(name = "name", required = false) String name,
			@RequestParam(name = "category", required = false) String category) {
		return productService.search(name, category);
	}

	/** POST /api/products: saves a new product. 201, 400, or 409 if the seller is INACTIVE. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Product> create(@Valid @RequestBody Product product) {
		return productService.create(product);
	}

	/** PUT /api/products/{id}: replaces a product's data. 200, 400, 404, or 409 for an INACTIVE seller. */
	@PutMapping("/{id}")
	public Mono<Product> update(@PathVariable("id") Integer id, @Valid @RequestBody Product product) {
		return productService.update(id, product);
	}

	/** DELETE /api/products/{id}: 204 or 404. */
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable("id") Integer id) {
		return productService.delete(id);
	}
}
