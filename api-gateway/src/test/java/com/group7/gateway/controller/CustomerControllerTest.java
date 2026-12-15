/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.controller;

import static org.mockito.ArgumentMatchers.any;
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

import com.group7.gateway.client.CustomerClient;
import com.group7.gateway.model.Customer;

import reactor.core.publisher.Mono;

// Tests CustomerController with a mocked CustomerClient
@WebFluxTest(CustomerController.class)
class CustomerControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private CustomerClient customerClient;

	// A valid POST answers 201
	@Test
	void createReturns201() {
		Customer customer = new Customer();
		customer.setCustomerId(1);
		customer.setFirstName("Sam");
		when(customerClient.create(any(Customer.class))).thenReturn(Mono.just(customer));

		webTestClient.post().uri("/api/customers").bodyValue(customer).exchange()
				.expectStatus().isCreated()
				.expectBody().jsonPath("$.firstName").isEqualTo("Sam");
	}

	// A 400 with field errors from marketplace-service reaches the caller unchanged
	@Test
	void validationErrorsArePassedOn() {
		String body = "{\"status\":400,\"message\":\"Validation failed.\","
				+ "\"errors\":{\"email\":\"Email is not a valid address.\"}}";
		when(customerClient.create(any(Customer.class))).thenReturn(Mono.error(WebClientResponseException.create(
				HttpStatus.BAD_REQUEST, "Bad Request", new HttpHeaders(),
				body.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8, null)));

		webTestClient.post().uri("/api/customers").bodyValue(new Customer()).exchange()
				.expectStatus().isBadRequest()
				.expectBody().jsonPath("$.errors.email").isEqualTo("Email is not a valid address.");
	}
}
