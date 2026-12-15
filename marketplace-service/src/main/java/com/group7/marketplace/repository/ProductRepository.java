/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import com.group7.marketplace.model.Product;
public interface ProductRepository extends ReactiveMongoRepository<Product,Integer> {
 // Finds the saved product with the highest ID for ID assignment.
 Mono<Product> findFirstByOrderByProductIdDesc();
 // Lists products owned by the given seller.
 Flux<Product> findBySellerId(Integer sellerId);
 // Counts products owned by the given seller.
 Mono<Long> countBySellerId(Integer sellerId);
 // Finds product names containing the search text, ignoring case.
 Flux<Product> findByProductNameContainingIgnoreCase(String name);
 // Finds products in the exact category.
 Flux<Product> findByCategory(String category);
 // Finds products matching both name and category filters.
 Flux<Product> findByProductNameContainingIgnoreCaseAndCategory(String name,String category);
}
