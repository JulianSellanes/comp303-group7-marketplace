package com.group7.gateway.model;

// Body of PATCH /api/orders/{id}/status, for example { "status": "PROCESSING" }
public class OrderStatusRequest {
	private String status;

	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
}
