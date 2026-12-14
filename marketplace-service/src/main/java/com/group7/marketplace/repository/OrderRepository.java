/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.group7.marketplace.model.CustomerOrder;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Reactive repository for orders. Spring Data builds each query from the method name. */
public interface OrderRepository extends ReactiveMongoRepository<CustomerOrder, Integer> {

	/** Returns the order with the highest ID, used for the next ID. */
	Mono<CustomerOrder> findFirstByOrderByOrderIdDesc();

	/** Returns one customer's orders, newest first. */
	Flux<CustomerOrder> findByCustomerIdOrderByOrderDateDesc(Integer customerId);

	/** Counts one customer's orders. */
	Mono<Long> countByCustomerId(Integer customerId);
}
