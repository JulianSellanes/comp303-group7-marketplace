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
import com.group7.marketplace.model.Seller;
import com.group7.marketplace.service.SellerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(value = SellerController.class, properties = "eureka.client.enabled=false")
@Import(SecurityConfig.class)
class SellerControllerTest {
    @Autowired WebTestClient client;
    @MockitoBean SellerService service;

    // Verifies that request without credentials is unauthorized.
    @Test void requestWithoutCredentialsIsUnauthorized(){client.get().uri("/api/sellers").exchange().expectStatus().isUnauthorized();}
    // Verifies that user cannot call api.
    @Test void userCannotCallApi(){client.get().uri("/api/sellers").headers(h->h.setBasicAuth("user","user123")).exchange().expectStatus().isForbidden();}
    // Verifies a missing seller is returned as a 404 JSON response.
    @Test void missingSellerReturnsNotFoundJson(){when(service.getById(999)).thenReturn(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Seller 999 was not found.")));client.get().uri("/api/sellers/999").headers(h->h.setBasicAuth("admin","admin123")).exchange().expectStatus().isNotFound().expectBody().jsonPath("$.message").isEqualTo("Seller 999 was not found.");}
    // Verifies that valid admin post returns created.
    @Test void validAdminPostReturnsCreated(){
        when(service.create(any(Seller.class))).thenAnswer(call->{Seller s=call.getArgument(0);s.setSellerId(1);return Mono.just(s);});
        client.post().uri("/api/sellers").headers(h->h.setBasicAuth("admin","admin123")).contentType(MediaType.APPLICATION_JSON)
            .bodyValue("{\"sellerName\":\"Morgan Lee\",\"businessName\":\"Northstar Goods\",\"email\":\"morgan@example.com\",\"phone\":\"555-0101\",\"businessAddress\":\"10 King St\",\"status\":\"ACTIVE\"}")
            .exchange().expectStatus().isCreated().expectBody().jsonPath("$.sellerId").isEqualTo(1);
    }
    // Verifies that invalid admin post returns field errors.
    @Test void invalidAdminPostReturnsFieldErrors(){
        client.post().uri("/api/sellers").headers(h->h.setBasicAuth("admin","admin123")).contentType(MediaType.APPLICATION_JSON).bodyValue("{}")
            .exchange().expectStatus().isBadRequest().expectBody().jsonPath("$.errors.sellerName").exists();
    }
}
