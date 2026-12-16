/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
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
