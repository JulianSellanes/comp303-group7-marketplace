/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: 2026-12-14
 */
package com.group7.marketplace.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import com.group7.marketplace.config.SecurityConfig;
import com.group7.marketplace.model.Product;
import com.group7.marketplace.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(value = ProductController.class, properties = "eureka.client.enabled=false") @Import(SecurityConfig.class)
class ProductControllerTest {
    @Autowired WebTestClient client;
    @MockitoBean ProductService service;
    // Verifies that unauthenticated request is unauthorized.
    @Test void unauthenticatedRequestIsUnauthorized(){client.get().uri("/api/products").exchange().expectStatus().isUnauthorized();}
    // Verifies that user is forbidden from api.
    @Test void userIsForbiddenFromApi(){client.get().uri("/api/products").headers(h->h.setBasicAuth("user","user123")).exchange().expectStatus().isForbidden();}
    // Verifies that product search accepts optional filters.
    @Test void productSearchAcceptsOptionalFilters(){when(service.search("lamp","Home")).thenReturn(reactor.core.publisher.Flux.empty());client.get().uri("/api/products/search?name=lamp&category=Home").headers(h->h.setBasicAuth("admin","admin123")).exchange().expectStatus().isOk();}
    // Verifies that admin can create valid product.
    @Test void adminCanCreateValidProduct(){when(service.create(any(Product.class))).thenAnswer(call->{Product p=call.getArgument(0);p.setProductId(2);return Mono.just(p);});client.post().uri("/api/products").headers(h->h.setBasicAuth("admin","admin123")).contentType(MediaType.APPLICATION_JSON).bodyValue("{\"productName\":\"Desk Lamp\",\"description\":\"LED lamp\",\"category\":\"Home\",\"price\":25.0,\"quantityAvailable\":2,\"sellerId\":1,\"status\":\"AVAILABLE\"}").exchange().expectStatus().isCreated();}
}
