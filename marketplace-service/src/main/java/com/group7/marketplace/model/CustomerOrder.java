/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** An order, saved in the orders collection. Not called Order, to avoid Spring's {@code @Order}. */
@Document(collection = "orders")
@JsonPropertyOrder({ "orderId", "customerId", "items", "totalAmount", "orderDate", "shippingAddress", "status" })
public class CustomerOrder {

	@Id
	private Integer orderId;

	@NotNull(message = "Customer ID is required.")
	private Integer customerId;

	@NotEmpty(message = "An order needs at least one item.")
	@Valid
	private List<OrderItem> items = new ArrayList<>();

	private Double totalAmount;

	private LocalDateTime orderDate;

	// Optional. When blank, OrderService uses the customer's address
	private String shippingAddress;

	private OrderStatus status;

	/** Empty constructor for Spring and Jackson. */
	public CustomerOrder() {
	}

	// Getters and setters

	public Integer getOrderId() {
		return orderId;
	}

	public void setOrderId(Integer orderId) {
		this.orderId = orderId;
	}

	public Integer getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Integer customerId) {
		this.customerId = customerId;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}

	public Double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(Double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public LocalDateTime getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDateTime orderDate) {
		this.orderDate = orderDate;
	}

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}
}
