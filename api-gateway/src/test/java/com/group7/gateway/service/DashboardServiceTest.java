/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.group7.gateway.client.CustomerClient;
import com.group7.gateway.client.OrderClient;
import com.group7.gateway.client.ProductClient;
import com.group7.gateway.client.SellerClient;
import com.group7.gateway.model.Customer;
import com.group7.gateway.model.CustomerOrder;
import com.group7.gateway.model.Product;
import com.group7.gateway.model.Seller;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

// Tests DashboardService with mocked clients, without Spring
@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

	@Mock
	private SellerClient sellerClient;
	@Mock
	private ProductClient productClient;
	@Mock
	private CustomerClient customerClient;
	@Mock
	private OrderClient orderClient;

	@InjectMocks
	private DashboardService dashboardService;

	// Builds a product with a stock level and a status
	private Product product(int id, int quantity, String status) {
		Product product = new Product();
		product.setProductId(id);
		product.setQuantityAvailable(quantity);
		product.setStatus(status);
		return product;
	}

	// Builds an order with a status
	private CustomerOrder order(String status) {
		CustomerOrder order = new CustomerOrder();
		order.setStatus(status);
		return order;
	}

	// The counts, the status totals and the low-stock list are right
	@Test
	void buildsSummary() {
		when(sellerClient.getAll()).thenReturn(Flux.just(new Seller(), new Seller()));
		when(productClient.getAll()).thenReturn(Flux.just(
				product(1, 50, "AVAILABLE"),
				product(2, 3, "AVAILABLE"),
				product(3, 0, "OUT_OF_STOCK"),
				product(4, 1, "DISCONTINUED")));
		when(customerClient.getAll()).thenReturn(Flux.just(new Customer()));
		when(orderClient.getAll()).thenReturn(Flux.just(order("PLACED"), order("PLACED"), order("SHIPPED")));

		StepVerifier.create(dashboardService.getSummary())
				.assertNext(summary -> {
					assertEquals(2, summary.getSellers());
					assertEquals(4, summary.getProducts());
					assertEquals(1, summary.getCustomers());
					assertEquals(3, summary.getOrders());
					assertEquals(2L, summary.getOrdersByStatus().get("PLACED"));
					assertEquals(1L, summary.getOrdersByStatus().get("SHIPPED"));
					assertEquals(0L, summary.getOrdersByStatus().get("DELIVERED"));
					// products 2 and 3 are low; 4 is low but DISCONTINUED
					assertEquals(2, summary.getLowStockProducts().size());
				})
				.verifyComplete();
	}
}
