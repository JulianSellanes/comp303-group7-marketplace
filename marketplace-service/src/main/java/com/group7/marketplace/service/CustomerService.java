/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.service;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.group7.marketplace.model.Customer;
import com.group7.marketplace.repository.CustomerRepository;
import com.group7.marketplace.repository.OrderRepository;
import reactor.core.publisher.*;
@Service
public class CustomerService {
 private final CustomerRepository repo; private final OrderRepository orders;
 public CustomerService(CustomerRepository repo,OrderRepository orders){this.repo=repo;this.orders=orders;}
 // Returns every customer.
 public Flux<Customer> getAll(){return repo.findAll();}
 // Counts saved customers for the dashboard.
 public Mono<Long> count(){return repo.count();}
 // Finds one customer or reports that its ID is missing.
 public Mono<Customer> getById(Integer id){return repo.findById(id).switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer "+id+" was not found.")));}
 // Assigns the next customer ID before saving.
 public Mono<Customer> create(Customer c){c.setCustomerId(null);return repo.findFirstByOrderByCustomerIdDesc().defaultIfEmpty(new Customer()).map(last->{c.setCustomerId(last.getCustomerId()==null?1:last.getCustomerId()+1);return c;}).flatMap(repo::save);}
 // Updates an existing customer using the ID from the route.
 public Mono<Customer> update(Integer id,Customer c){return getById(id).flatMap(old->{c.setCustomerId(id);return repo.save(c);});}
 // Deletes a customer only when no orders refer to it.
 public Mono<Void> delete(Integer id){return getById(id).flatMap(c->orders.countByCustomerId(id).flatMap(n->n>0?Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,"Customer "+id+" has "+n+" orders, so it cannot be deleted.")):repo.delete(c)));}
}
