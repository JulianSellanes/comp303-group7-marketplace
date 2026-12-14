/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.group7.marketplace.model.Product;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Reactive repository for products. Spring Data builds each query from the method name. */
public interface ProductRepository extends ReactiveMongoRepository<Product, Integer> {

	/** Returns the product with the highest ID, used for the next ID. */
	Mono<Product> findFirstByOrderByProductIdDesc();

	/** Returns one seller's products. */
	Flux<Product> findBySellerId(Integer sellerId);

	/** Counts one seller's products. */
	Mono<Long> countBySellerId(Integer sellerId);

	/** Returns the products whose name contains the text, ignoring case. */
	Flux<Product> findByProductNameContainingIgnoreCase(String name);

	/** Returns the products of one category. */
	Flux<Product> findByCategory(String category);

	/** Returns the products of one category whose name contains the text, ignoring case. */
	Flux<Product> findByProductNameContainingIgnoreCaseAndCategory(String name, String category);
}
