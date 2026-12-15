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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.group7.gateway.client.ProductClient;
import com.group7.gateway.model.Product;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Tests ProductController with a mocked ProductClient
@WebFluxTest(ProductController.class)
class ProductControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private ProductClient productClient;

	// Builds a product for the tests
	private Product sampleProduct() {
		Product product = new Product();
		product.setProductId(2);
		product.setProductName("USB-C Charger");
		product.setDescription("65 W charger");
		product.setCategory("Electronics");
		product.setPrice(34.5);
		product.setQuantityAvailable(10);
		product.setSellerId(1);
		product.setStatus("AVAILABLE");
		return product;
	}

	// Search passes the name on and leaves out the missing category
	@Test
	void searchByNameOnly() {
		when(productClient.search("charger", null)).thenReturn(Flux.just(sampleProduct()));

		webTestClient.get().uri("/api/products/search?name=charger").exchange()
				.expectStatus().isOk()
				.expectBody().jsonPath("$[0].productName").isEqualTo("USB-C Charger");
	}

	// GET /api/products/seller/{id} answers with that seller's products
	@Test
	void getBySeller() {
		when(productClient.getBySeller(1)).thenReturn(Flux.just(sampleProduct()));

		webTestClient.get().uri("/api/products/seller/1").exchange()
				.expectStatus().isOk()
				.expectBodyList(Product.class).hasSize(1);
	}

	// PUT answers 200 with the updated product
	@Test
	void updateReturns200() {
		when(productClient.update(eq(2), any(Product.class))).thenReturn(Mono.just(sampleProduct()));

		webTestClient.put().uri("/api/products/2").bodyValue(sampleProduct()).exchange()
				.expectStatus().isOk()
				.expectBody().jsonPath("$.productId").isEqualTo(2);
	}
}
