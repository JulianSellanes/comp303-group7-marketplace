package com.group7.gateway.model;

// Body of PUT /api/orders/{id}, for example { "shippingAddress": "100 Main St, Toronto" }
public class OrderUpdateRequest {
	private String shippingAddress;

	public String getShippingAddress() {
		return shippingAddress;
	}
	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}
}
