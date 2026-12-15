/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.group7.gateway.client.SellerClient;
import com.group7.gateway.model.Seller;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Tests SellerController and GatewayExceptionHandler with a mocked SellerClient
@WebFluxTest(SellerController.class)
class SellerControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private SellerClient sellerClient;

	// Builds a seller for the tests
	private Seller sampleSeller() {
		Seller seller = new Seller();
		seller.setSellerId(1);
		seller.setSellerName("Ana Lopez");
		seller.setBusinessName("Ana's Books");
		seller.setEmail("ana@example.com");
		seller.setPhone("416-555-0101");
		seller.setBusinessAddress("1 King St, Toronto");
		seller.setStatus("ACTIVE");
		return seller;
	}

	// GET /api/sellers answers 200 with the list from marketplace-service
	@Test
	void getAllReturnsSellers() {
		when(sellerClient.getAll()).thenReturn(Flux.just(sampleSeller()));

		webTestClient.get().uri("/api/sellers").exchange()
				.expectStatus().isOk()
				.expectBodyList(Seller.class).hasSize(1);
	}

	// A valid POST answers 201 with the saved seller
	@Test
	void createReturns201() {
		when(sellerClient.create(any(Seller.class))).thenReturn(Mono.just(sampleSeller()));

		webTestClient.post().uri("/api/sellers").bodyValue(sampleSeller()).exchange()
				.expectStatus().isCreated()
				.expectBody().jsonPath("$.sellerId").isEqualTo(1);
	}

	// DELETE answers 204
	@Test
	void deleteReturns204() {
		when(sellerClient.delete(1)).thenReturn(Mono.empty());

		webTestClient.delete().uri("/api/sellers/1").exchange()
				.expectStatus().isNoContent();
	}

	// A 404 from marketplace-service reaches the caller as 404 with the same JSON
	@Test
	void notFoundIsPassedOn() {
		String body = "{\"status\":404,\"message\":\"Seller 99 was not found.\"}";
		when(sellerClient.getById(99)).thenReturn(Mono.error(WebClientResponseException.create(
				HttpStatus.NOT_FOUND, "Not Found", new HttpHeaders(),
				body.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8, null)));

		webTestClient.get().uri("/api/sellers/99").exchange()
				.expectStatus().isNotFound()
				.expectBody().json(body);
	}

	// When marketplace-service doesn't answer, the gateway answers 503
	@Test
	void serviceDownGives503() {
		when(sellerClient.getAll()).thenReturn(Flux.error(new WebClientRequestException(
				new ConnectException("Connection refused"), HttpMethod.GET,
				URI.create("http://marketplace-service/api/sellers"), new HttpHeaders())));

		webTestClient.get().uri("/api/sellers").exchange()
				.expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
				.expectBody().jsonPath("$.message")
				.isEqualTo("marketplace-service is not available. Try again in a minute.");
	}

	// A 401 from marketplace-service means the gateway's password is wrong: answer 502
	@Test
	void unauthorizedGives502() {
		when(sellerClient.getAll()).thenReturn(Flux.error(WebClientResponseException.create(
				HttpStatus.UNAUTHORIZED, "Unauthorized", new HttpHeaders(), new byte[0],
				StandardCharsets.UTF_8, null)));

		webTestClient.get().uri("/api/sellers").exchange()
				.expectStatus().isEqualTo(HttpStatus.BAD_GATEWAY);
	}
}
