/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.group7.marketplace.model.Customer;

import reactor.core.publisher.Mono;

/** Reactive repository for customers. Spring Data builds each query from the method name. */
public interface CustomerRepository extends ReactiveMongoRepository<Customer, Integer> {

	/** Returns the customer with the highest ID, used for the next ID. */
	Mono<Customer> findFirstByOrderByCustomerIdDesc();
}
