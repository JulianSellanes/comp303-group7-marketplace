/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.controller;
import com.group7.marketplace.model.*; import com.group7.marketplace.service.OrderService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.*;
@RestController @RequestMapping("/api/orders")
public class OrderController {
 private final OrderService service; public OrderController(OrderService s){service=s;}
    // Returns all orders, newest first.
 @GetMapping public Flux<CustomerOrder> all(){return service.getAll();}
    // Returns one order by ID.
 @GetMapping("/{id}") public Mono<CustomerOrder> one(@PathVariable Integer id){return service.getById(id);}
    // Returns orders belonging to a customer.
 @GetMapping("/customer/{customerId}") public Flux<CustomerOrder> customer(@PathVariable Integer customerId){return service.getByCustomer(customerId);}
    // Validates and places an order.
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mono<CustomerOrder> create(@Valid @RequestBody CustomerOrder o){return service.placeOrder(o);}
    // Updates the shipping address of an eligible order.
 @PutMapping("/{id}") public Mono<CustomerOrder> update(@PathVariable Integer id,@Valid @RequestBody OrderUpdateRequest r){return service.updateShippingAddress(id,r);}
    // Advances an order to the requested next status.
 @PatchMapping("/{id}/status") public Mono<CustomerOrder> status(@PathVariable Integer id,@Valid @RequestBody OrderStatusRequest r){return service.updateStatus(id,r);}
    // Cancels an eligible order and restores stock.
 @PatchMapping("/{id}/cancel") public Mono<CustomerOrder> cancel(@PathVariable Integer id){return service.cancel(id);}
    // Deletes an order that is cancelled or delivered.
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public Mono<Void> delete(@PathVariable Integer id){return service.delete(id);}
}
