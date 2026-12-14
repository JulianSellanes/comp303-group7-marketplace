/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.group7.marketplace.model.Customer;
import com.group7.marketplace.repository.CustomerRepository;
import com.group7.marketplace.repository.OrderRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Business rules for customers. */
@Service
public class CustomerService {

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private OrderRepository orderRepository;

	/** Returns every customer. */
	public Flux<Customer> getAll() {
		return customerRepository.findAll();
	}

	/** Returns one customer, or a 404 error. */
	public Mono<Customer> getById(Integer id) {
		return customerRepository.findById(id).switchIfEmpty(
				Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + id + " was not found.")));
	}

	/** Saves a new customer with the next ID. */
	public Mono<Customer> create(Customer customer) {
		return nextId().flatMap(id -> {
			customer.setCustomerId(id);
			return customerRepository.save(customer);
		});
	}

	/** Replaces a customer's data but keeps its ID. 404 if not found. */
	public Mono<Customer> update(Integer id, Customer customer) {
		customer.setCustomerId(id);
		return getById(id).then(customerRepository.save(customer));
	}

	/** Deletes a customer. 404 if not found, 409 if it has orders. */
	public Mono<Void> delete(Integer id) {
		return getById(id)
				.then(orderRepository.countByCustomerId(id))
				.flatMap(count -> {
					if (count > 0) {
						String orders = count == 1 ? "1 order" : count + " orders";
						return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,
								"Customer " + id + " has " + orders + ", so it cannot be deleted."));
					}
					return customerRepository.deleteById(id);
				});
	}

	/** Returns the highest saved ID plus one, or 1 for the first customer. */
	private Mono<Integer> nextId() {
		return customerRepository.findFirstByOrderByCustomerIdDesc()
				.map(last -> last.getCustomerId() + 1)
				.defaultIfEmpty(1);
	}
}
