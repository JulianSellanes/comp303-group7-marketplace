/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.controller;
import com.group7.marketplace.model.Seller; import com.group7.marketplace.service.SellerService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.*;
@RestController @RequestMapping("/api/sellers")
public class SellerController {
 private final SellerService service; public SellerController(SellerService s){service=s;}
    // Returns the seller collection.
 @GetMapping public Flux<Seller> all(){return service.getAll();}
    // Returns one seller by ID.
 @GetMapping("/{id}") public Mono<Seller> one(@PathVariable Integer id){return service.getById(id);}
    // Validates and creates a seller.
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mono<Seller> create(@Valid @RequestBody Seller s){return service.create(s);}
    // Validates and updates the seller at the route ID.
 @PutMapping("/{id}") public Mono<Seller> update(@PathVariable Integer id,@Valid @RequestBody Seller s){return service.update(id,s);}
    // Deletes a seller when it has no products.
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public Mono<Void> delete(@PathVariable Integer id){return service.delete(id);}
}
