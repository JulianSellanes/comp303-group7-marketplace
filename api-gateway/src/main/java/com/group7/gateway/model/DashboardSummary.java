/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

// The answer of GET /api/dashboard: counts, orders per status and low-stock products
@JsonPropertyOrder({"sellers", "products", "customers", "orders", "ordersByStatus", "lowStockProducts"})
public class DashboardSummary {
	private long sellers;
	private long products;
	private long customers;
	private long orders;
	private Map<String, Long> ordersByStatus;
	private List<Product> lowStockProducts;

	// Getters and setters

	public long getSellers() {
		return sellers;
	}
	public void setSellers(long sellers) {
		this.sellers = sellers;
	}
	public long getProducts() {
		return products;
	}
	public void setProducts(long products) {
		this.products = products;
	}
	public long getCustomers() {
		return customers;
	}
	public void setCustomers(long customers) {
		this.customers = customers;
	}
	public long getOrders() {
		return orders;
	}
	public void setOrders(long orders) {
		this.orders = orders;
	}
	public Map<String, Long> getOrdersByStatus() {
		return ordersByStatus;
	}
	public void setOrdersByStatus(Map<String, Long> ordersByStatus) {
		this.ordersByStatus = ordersByStatus;
	}
	public List<Product> getLowStockProducts() {
		return lowStockProducts;
	}
	public void setLowStockProducts(List<Product> lowStockProducts) {
		this.lowStockProducts = lowStockProducts;
	}
}
