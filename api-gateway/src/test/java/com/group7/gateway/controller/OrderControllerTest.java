/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.group7.gateway.client.OrderClient;
import com.group7.gateway.model.CustomerOrder;
import com.group7.gateway.model.OrderStatusRequest;

import reactor.core.publisher.Mono;

// Tests OrderController with a mocked OrderClient
@WebFluxTest(OrderController.class)
class OrderControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private OrderClient orderClient;

	// Builds a 409 error like marketplace-service sends it
	private WebClientResponseException conflict(String message) {
		String body = "{\"status\":409,\"message\":\"" + message + "\"}";
		return WebClientResponseException.create(HttpStatus.CONFLICT, "Conflict", new HttpHeaders(),
				body.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8, null);
	}

	// Not enough stock: the 409 reaches the caller with the same message
	@Test
	void notEnoughStockGives409() {
		when(orderClient.placeOrder(any(CustomerOrder.class)))
				.thenReturn(Mono.error(conflict("Only 3 units of Wireless Mouse are left.")));

		webTestClient.post().uri("/api/orders").bodyValue(new CustomerOrder()).exchange()
				.expectStatus().isEqualTo(HttpStatus.CONFLICT)
				.expectBody().jsonPath("$.message").isEqualTo("Only 3 units of Wireless Mouse are left.");
	}

	// PATCH /status answers 200 with the updated order
	@Test
	void updateStatusReturns200() {
		CustomerOrder order = new CustomerOrder();
		order.setOrderId(5);
		order.setStatus("PROCESSING");
		when(orderClient.updateStatus(eq(5), any(OrderStatusRequest.class))).thenReturn(Mono.just(order));

		OrderStatusRequest request = new OrderStatusRequest();
		request.setStatus("PROCESSING");
		webTestClient.patch().uri("/api/orders/5/status").bodyValue(request).exchange()
				.expectStatus().isOk()
				.expectBody().jsonPath("$.status").isEqualTo("PROCESSING");
	}

	// Cancelling a shipped order: the 409 is passed on
	@Test
	void cancelShippedGives409() {
		when(orderClient.cancel(5)).thenReturn(Mono.error(conflict("Order 5 is SHIPPED and cannot be cancelled.")));

		webTestClient.patch().uri("/api/orders/5/cancel").exchange()
				.expectStatus().isEqualTo(HttpStatus.CONFLICT);
	}
}
