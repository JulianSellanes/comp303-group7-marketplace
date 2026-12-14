/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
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
