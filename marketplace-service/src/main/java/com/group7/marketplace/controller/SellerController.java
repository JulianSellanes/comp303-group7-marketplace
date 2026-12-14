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

import com.group7.marketplace.model.Seller;
import com.group7.marketplace.service.SellerService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** REST API for sellers. */
@RestController
@RequestMapping("/api/sellers")
public class SellerController {

	@Autowired
	private SellerService sellerService;

	/** GET /api/sellers: every seller. */
	@GetMapping
	public Flux<Seller> getAll() {
		return sellerService.getAll();
	}

	/** GET /api/sellers/{id}: one seller, or 404. */
	@GetMapping("/{id}")
	public Mono<Seller> getById(@PathVariable("id") Integer id) {
		return sellerService.getById(id);
	}

	/** POST /api/sellers: saves a new seller. 201 or 400. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Seller> create(@Valid @RequestBody Seller seller) {
		return sellerService.create(seller);
	}

	/** PUT /api/sellers/{id}: replaces a seller's data. 200, 400 or 404. */
	@PutMapping("/{id}")
	public Mono<Seller> update(@PathVariable("id") Integer id, @Valid @RequestBody Seller seller) {
		return sellerService.update(id, seller);
	}

	/** DELETE /api/sellers/{id}: 204, 404, or 409 if the seller still has products. */
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable("id") Integer id) {
		return sellerService.delete(id);
	}
}
