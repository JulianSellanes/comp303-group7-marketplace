/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import com.group7.marketplace.model.CustomerOrder;
public interface OrderRepository extends ReactiveMongoRepository<CustomerOrder,Integer> {
 // Finds the saved order with the highest ID for ID assignment.
 Mono<CustomerOrder> findFirstByOrderByOrderIdDesc();
 // Lists a customer's orders from newest to oldest.
 Flux<CustomerOrder> findByCustomerIdOrderByOrderDateDesc(Integer customerId);
 // Counts the orders belonging to a customer.
 Mono<Long> countByCustomerId(Integer customerId);
 // Checks whether a customer has any orders.
 Mono<Boolean> existsByCustomerId(Integer customerId);
 // Lists all orders from newest to oldest.
 default Flux<CustomerOrder> findNewestFirst(){return findAll(Sort.by(Sort.Direction.DESC,"orderDate"));}
}
