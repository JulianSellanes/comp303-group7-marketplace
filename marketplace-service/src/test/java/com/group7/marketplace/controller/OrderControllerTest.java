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
import com.group7.marketplace.model.CustomerOrder;
import com.group7.marketplace.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(value = OrderController.class, properties = "eureka.client.enabled=false") @Import(SecurityConfig.class)
class OrderControllerTest {
    @Autowired WebTestClient client;
    @MockitoBean OrderService service;
    // Verifies that unauthenticated request is unauthorized.
    @Test void unauthenticatedRequestIsUnauthorized(){client.get().uri("/api/orders").exchange().expectStatus().isUnauthorized();}
    // Verifies that user is forbidden from api.
    @Test void userIsForbiddenFromApi(){client.get().uri("/api/orders").headers(h->h.setBasicAuth("user","user123")).exchange().expectStatus().isForbidden();}
    // Verifies that admin can submit order.
    @Test void adminCanSubmitOrder(){CustomerOrder order=new CustomerOrder();order.setOrderId(1);when(service.placeOrder(any(CustomerOrder.class))).thenReturn(Mono.just(order));client.post().uri("/api/orders").headers(h->h.setBasicAuth("admin","admin123")).contentType(MediaType.APPLICATION_JSON).bodyValue("{\"customerId\":1,\"items\":[{\"productId\":1,\"quantity\":1}]}").exchange().expectStatus().isCreated();}
}
