/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: 2026-12-14
 */
package com.group7.marketplace.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.group7.marketplace.model.*;
import com.group7.marketplace.repository.ProductRepository;
import com.group7.marketplace.repository.SellerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock ProductRepository products;
    @Mock SellerRepository sellers;
    @InjectMocks ProductService service;

    // Verifies that create rejects unknown seller.
    @Test void createRejectsUnknownSeller() {
        Product p=product(); when(sellers.findById(99)).thenReturn(Mono.empty());
        when(products.findFirstByOrderByProductIdDesc()).thenReturn(Mono.empty());
        StepVerifier.create(service.create(p)).expectErrorSatisfies(e->assertEquals(HttpStatus.BAD_REQUEST,((ResponseStatusException)e).getStatusCode())).verify();
        verify(products,never()).save(any(Product.class));
    }

    // Verifies that create rejects inactive seller.
    @Test void createRejectsInactiveSeller() {
        Product p=product(); Seller seller=new Seller();seller.setSellerId(99);seller.setStatus(SellerStatus.INACTIVE);when(sellers.findById(99)).thenReturn(Mono.just(seller));
        when(products.findFirstByOrderByProductIdDesc()).thenReturn(Mono.empty());
        StepVerifier.create(service.create(p)).expectErrorSatisfies(e->assertEquals(HttpStatus.CONFLICT,((ResponseStatusException)e).getStatusCode())).verify();
        verify(products,never()).save(any(Product.class));
    }

    // Verifies that stock status follows quantity unless discontinued.
    @Test void stockStatusFollowsQuantityUnlessDiscontinued() {
        Product p=product();p.setQuantityAvailable(0);service.applyStockStatus(p);assertEquals(ProductStatus.OUT_OF_STOCK,p.getStatus());
        p.setQuantityAvailable(2);service.applyStockStatus(p);assertEquals(ProductStatus.AVAILABLE,p.getStatus());
        p.setStatus(ProductStatus.DISCONTINUED);p.setQuantityAvailable(0);service.applyStockStatus(p);assertEquals(ProductStatus.DISCONTINUED,p.getStatus());
    }

    // Verifies that search supports each combination.
    @Test void searchSupportsEachCombination() {
        when(products.findByProductNameContainingIgnoreCase("lamp")).thenReturn(Flux.empty());
        when(products.findByCategory("Home")).thenReturn(Flux.empty());
        when(products.findByProductNameContainingIgnoreCaseAndCategory("lamp","Home")).thenReturn(Flux.empty());
        when(products.findAll()).thenReturn(Flux.empty());
        StepVerifier.create(service.search("lamp",null)).verifyComplete();
        StepVerifier.create(service.search(null,"Home")).verifyComplete();
        StepVerifier.create(service.search("lamp","Home")).verifyComplete();
        StepVerifier.create(service.search(null,null)).verifyComplete();
        verify(products).findByProductNameContainingIgnoreCase("lamp");verify(products).findByCategory("Home");
        verify(products).findByProductNameContainingIgnoreCaseAndCategory("lamp","Home");verify(products).findAll();
    }

    // Builds a valid product for the stock and seller checks.
    private Product product(){Product p=new Product();p.setProductName("Desk Lamp");p.setDescription("Lamp");p.setCategory("Home");p.setPrice(15.0);p.setQuantityAvailable(3);p.setSellerId(99);return p;}
}
