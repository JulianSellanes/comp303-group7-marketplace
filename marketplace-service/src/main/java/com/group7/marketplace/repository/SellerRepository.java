/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.repository;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;
import com.group7.marketplace.model.Seller;
public interface SellerRepository extends ReactiveMongoRepository<Seller,Integer> {
    // Finds the saved seller with the highest ID for ID assignment.
    Mono<Seller> findFirstByOrderBySellerIdDesc();
}
