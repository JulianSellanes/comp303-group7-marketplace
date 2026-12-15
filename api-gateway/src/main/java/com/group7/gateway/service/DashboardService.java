/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.group7.gateway.client.CustomerClient;
import com.group7.gateway.client.OrderClient;
import com.group7.gateway.client.ProductClient;
import com.group7.gateway.client.SellerClient;
import com.group7.gateway.model.CustomerOrder;
import com.group7.gateway.model.DashboardSummary;
import com.group7.gateway.model.Product;

import reactor.core.publisher.Mono;

// Builds the dashboard from four calls to marketplace-service that run at the same time
@Service
public class DashboardService {
	// A product with this many units or fewer counts as low stock
	static final int LOW_STOCK_LIMIT = 5;
	// Every order status, in the order the dashboard shows them
	private static final List<String> STATUSES = List.of("PLACED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED");

	private final SellerClient sellerClient;
	private final ProductClient productClient;
	private final CustomerClient customerClient;
	private final OrderClient orderClient;

	// Spring passes in the four clients
	public DashboardService(SellerClient sellerClient, ProductClient productClient,
			CustomerClient customerClient, OrderClient orderClient) {
		this.sellerClient = sellerClient;
		this.productClient = productClient;
		this.customerClient = customerClient;
		this.orderClient = orderClient;
	}

	// Makes the four list calls in parallel with Mono.zip, then builds the summary once all have answered
	public Mono<DashboardSummary> getSummary() {
		return Mono.zip(
				sellerClient.getAll().count(),
				productClient.getAll().collectList(),
				customerClient.getAll().count(),
				orderClient.getAll().collectList())
			.map(results -> {
				DashboardSummary summary = new DashboardSummary();
				summary.setSellers(results.getT1());
				summary.setProducts(results.getT2().size());
				summary.setCustomers(results.getT3());
				summary.setOrders(results.getT4().size());
				summary.setOrdersByStatus(countByStatus(results.getT4()));
				summary.setLowStockProducts(findLowStock(results.getT2()));
				return summary;
			});
	}

	// Counts the orders in each status. Statuses with no orders show 0.
	private Map<String, Long> countByStatus(List<CustomerOrder> orders) {
		Map<String, Long> counts = new LinkedHashMap<>();
		STATUSES.forEach(status -> counts.put(status, 0L));
		orders.forEach(order -> counts.merge(order.getStatus(), 1L, Long::sum));
		return counts;
	}

	// Products with LOW_STOCK_LIMIT units or fewer that are not DISCONTINUED
	private List<Product> findLowStock(List<Product> products) {
		return products.stream()
				.filter(p -> p.getQuantityAvailable() != null && p.getQuantityAvailable() <= LOW_STOCK_LIMIT)
				.filter(p -> !"DISCONTINUED".equals(p.getStatus()))
				.toList();
	}
}
