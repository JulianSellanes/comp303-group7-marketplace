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

import com.group7.gateway.client.SellerClient;
import com.group7.gateway.model.Seller;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Seller endpoints for React. Each one forwards to marketplace-service through SellerClient.
@RestController
@RequestMapping("/api/sellers")
public class SellerController {
	private final SellerClient sellerClient;

	// Spring passes in the SellerClient
	public SellerController(SellerClient sellerClient) {
		this.sellerClient = sellerClient;
	}

	// GET /api/sellers: every seller
	@GetMapping
	public Flux<Seller> getAll() {
		return sellerClient.getAll();
	}

	// GET /api/sellers/{id}: one seller, or 404
	@GetMapping("/{id}")
	public Mono<Seller> getById(@PathVariable Integer id) {
		return sellerClient.getById(id);
	}

	// POST /api/sellers: adds a seller and answers 201
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Seller> create(@RequestBody Seller seller) {
		return sellerClient.create(seller);
	}

	// PUT /api/sellers/{id}: updates a seller
	@PutMapping("/{id}")
	public Mono<Seller> update(@PathVariable Integer id, @RequestBody Seller seller) {
		return sellerClient.update(id, seller);
	}

	// DELETE /api/sellers/{id}: deletes a seller and answers 204
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable Integer id) {
		return sellerClient.delete(id);
	}
}
