/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** One line of an order. It keeps a copy of the product's name and price, so old orders never change. */
@JsonPropertyOrder({ "productId", "productName", "unitPrice", "quantity", "subtotal" })
public class OrderItem {

	@NotNull(message = "Product ID is required.")
	private Integer productId;

	private String productName;

	private Double unitPrice;

	@NotNull(message = "Quantity is required.")
	@Positive(message = "Quantity must be more than 0.")
	private Integer quantity;

	private Double subtotal;

	/** Empty constructor for Spring and Jackson. */
	public OrderItem() {
	}

	// Getters and setters

	public Integer getProductId() {
		return productId;
	}

	public void setProductId(Integer productId) {
		this.productId = productId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public Double getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(Double unitPrice) {
		this.unitPrice = unitPrice;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public Double getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(Double subtotal) {
		this.subtotal = subtotal;
	}
}
