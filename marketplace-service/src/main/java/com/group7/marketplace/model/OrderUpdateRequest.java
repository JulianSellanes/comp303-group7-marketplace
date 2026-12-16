/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.model;

import jakarta.validation.constraints.NotBlank;

/** Body of PUT /api/orders/{id}, such as {@code { "shippingAddress": "12 Oak St, Toronto" }}. */
public class OrderUpdateRequest {

	@NotBlank(message = "Shipping address is required.")
	private String shippingAddress;

	/** Empty constructor for Jackson. */
	public OrderUpdateRequest() {
	}

	// Getter and setter

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}
}
