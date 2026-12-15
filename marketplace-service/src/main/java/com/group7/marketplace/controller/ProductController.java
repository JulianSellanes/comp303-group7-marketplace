/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.controller;
import com.group7.marketplace.model.Product; import com.group7.marketplace.service.ProductService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.*;
@RestController @RequestMapping("/api/products")
public class ProductController {
 private final ProductService service; public ProductController(ProductService s){service=s;}
    // Returns the product collection.
 @GetMapping public Flux<Product> all(){return service.getAll();}
    // Returns one product by ID.
 @GetMapping("/{id}") public Mono<Product> one(@PathVariable Integer id){return service.getById(id);}
    // Returns products for one seller.
 @GetMapping("/seller/{sellerId}") public Flux<Product> seller(@PathVariable Integer sellerId){return service.getBySeller(sellerId);}
    // Searches by the optional name and category filters.
 @GetMapping("/search") public Flux<Product> search(@RequestParam(required=false) String name,@RequestParam(required=false) String category){return service.search(name,category);}
    // Validates and creates a product.
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Mono<Product> create(@Valid @RequestBody Product p){return service.create(p);}
    // Validates and updates the product at the route ID.
 @PutMapping("/{id}") public Mono<Product> update(@PathVariable Integer id,@Valid @RequestBody Product p){return service.update(id,p);}
    // Deletes one product.
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public Mono<Void> delete(@PathVariable Integer id){return service.delete(id);}
}
