/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.controller;
import com.group7.marketplace.model.Customer; import com.group7.marketplace.service.CustomerService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.*;
@RestController @RequestMapping("/api/customers")
public class CustomerController {
 private final CustomerService service; public CustomerController(CustomerService s){service=s;}
    // Returns the customer collection.
 @GetMapping public Flux<Customer> all(){return service.getAll();}
    // Returns one customer by ID.
 @GetMapping("/{id}") public Mono<Customer> one(@PathVariable Integer id){return service.getById(id);}
    // Validates and registers a customer.
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mono<Customer> create(@Valid @RequestBody Customer c){return service.create(c);}
    // Validates and updates the customer at the route ID.
 @PutMapping("/{id}") public Mono<Customer> update(@PathVariable Integer id,@Valid @RequestBody Customer c){return service.update(id,c);}
    // Deletes a customer with no orders.
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public Mono<Void> delete(@PathVariable Integer id){return service.delete(id);}
}
