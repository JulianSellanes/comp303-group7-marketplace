/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.model;

import jakarta.validation.constraints.NotNull;

/** Body of PATCH /api/orders/{id}/status, such as {@code { "status": "SHIPPED" }}. */
public class OrderStatusRequest {

	@NotNull(message = "Status is required.")
	private OrderStatus status;

	/** Empty constructor for Jackson. */
	public OrderStatusRequest() {
	}

	// Getter and setter

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}
}
