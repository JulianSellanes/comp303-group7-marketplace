/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.service;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.group7.marketplace.model.Seller;
import com.group7.marketplace.repository.ProductRepository;
import com.group7.marketplace.repository.SellerRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Business rules for sellers. */
@Service
public class SellerService {

	@Autowired
	private SellerRepository sellerRepository;

	@Autowired
	private ProductRepository productRepository;

	/** Returns every seller. */
	public Flux<Seller> getAll() {
		return sellerRepository.findAll();
	}

	/** Returns one seller, or a 404 error. */
	public Mono<Seller> getById(Integer id) {
		return sellerRepository.findById(id).switchIfEmpty(
				Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller " + id + " was not found.")));
	}

	/** Saves a new seller with the next ID and today's date. */
	public Mono<Seller> create(Seller seller) {
		return nextId().flatMap(id -> {
			seller.setSellerId(id);
			seller.setRegistrationDate(LocalDate.now());
			return sellerRepository.save(seller);
		});
	}

	/** Replaces a seller's data but keeps its ID and registration date. 404 if not found. */
	public Mono<Seller> update(Integer id, Seller seller) {
		return getById(id).flatMap(existing -> {
			seller.setSellerId(id);
			seller.setRegistrationDate(existing.getRegistrationDate());
			return sellerRepository.save(seller);
		});
	}

	/** Deletes a seller. 404 if not found, 409 if it still has products. */
	public Mono<Void> delete(Integer id) {
		return getById(id)
				.then(productRepository.countBySellerId(id))
				.flatMap(count -> {
					if (count > 0) {
						String message = count == 1
								? "Seller " + id + " still has 1 product. Delete it first."
								: "Seller " + id + " still has " + count + " products. Delete them first.";
						return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT, message));
					}
					return sellerRepository.deleteById(id);
				});
	}

	/** Returns the highest saved ID plus one, or 1 for the first seller. */
	private Mono<Integer> nextId() {
		return sellerRepository.findFirstByOrderBySellerIdDesc()
				.map(last -> last.getSellerId() + 1)
				.defaultIfEmpty(1);
	}
}
