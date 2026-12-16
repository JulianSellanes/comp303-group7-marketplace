/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.group7.marketplace.model.Seller;

import reactor.core.publisher.Mono;

/** Reactive repository for sellers. Spring Data builds each query from the method name. */
public interface SellerRepository extends ReactiveMongoRepository<Seller, Integer> {

	/** Returns the seller with the highest ID, used for the next ID. */
	Mono<Seller> findFirstByOrderBySellerIdDesc();
}
