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
import com.group7.marketplace.model.Customer;
import com.group7.marketplace.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(value = CustomerController.class, properties = "eureka.client.enabled=false") @Import(SecurityConfig.class)
class CustomerControllerTest {
    @Autowired WebTestClient client;
    @MockitoBean CustomerService service;
    // Verifies that unauthenticated request is unauthorized.
    @Test void unauthenticatedRequestIsUnauthorized(){client.get().uri("/api/customers").exchange().expectStatus().isUnauthorized();}
    // Verifies that user is forbidden from api.
    @Test void userIsForbiddenFromApi(){client.get().uri("/api/customers").headers(h->h.setBasicAuth("user","user123")).exchange().expectStatus().isForbidden();}
    // Verifies that admin can register customer.
    @Test void adminCanRegisterCustomer(){when(service.create(any(Customer.class))).thenAnswer(call->{Customer c=call.getArgument(0);c.setCustomerId(1);return Mono.just(c);});client.post().uri("/api/customers").headers(h->h.setBasicAuth("admin","admin123")).contentType(MediaType.APPLICATION_JSON).bodyValue("{\"firstName\":\"Alex\",\"lastName\":\"Chen\",\"email\":\"alex@example.com\",\"phone\":\"555-0101\",\"shippingAddress\":\"1 Main St\",\"city\":\"Toronto\",\"country\":\"Canada\"}").exchange().expectStatus().isCreated();}
}
