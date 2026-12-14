/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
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
