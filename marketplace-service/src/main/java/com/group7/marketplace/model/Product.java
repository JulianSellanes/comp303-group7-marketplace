/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** A product a seller lists, saved in the products collection. */
@Document(collection = "products")
@JsonPropertyOrder({ "productId", "productName", "description", "category", "price", "quantityAvailable",
		"imageUrl", "sellerId", "status" })
public class Product {

	@Id
	private Integer productId;

	@NotBlank(message = "Product name is required.")
	private String productName;

	@NotBlank(message = "Description is required.")
	@Size(max = 500, message = "Description can be at most 500 characters.")
	private String description;

	// ^$| skips empty values, which @NotBlank reports
	@NotBlank(message = "Category is required.")
	@Pattern(regexp = "^$|Electronics|Clothing|Books|Home|Sports|Toys", message = "Category must be Electronics, Clothing, Books, Home, Sports or Toys.")
	private String category;

	@NotNull(message = "Price is required.")
	@Positive(message = "Price must be more than 0.")
	private Double price;

	@NotNull(message = "Quantity available is required.")
	@PositiveOrZero(message = "Quantity available can't be negative.")
	private Integer quantityAvailable;

	// Optional
	@Pattern(regexp = "^$|https?://.+", message = "Image URL must start with http:// or https://.")
	private String imageUrl;

	@NotNull(message = "Seller ID is required.")
	private Integer sellerId;

	@NotNull(message = "Status is required.")
	private ProductStatus status = ProductStatus.AVAILABLE;

	/** Empty constructor for Spring and Jackson. */
	public Product() {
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}

	public Integer getQuantityAvailable() {
		return quantityAvailable;
	}

	public void setQuantityAvailable(Integer quantityAvailable) {
		this.quantityAvailable = quantityAvailable;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public Integer getSellerId() {
		return sellerId;
	}

	public void setSellerId(Integer sellerId) {
		this.sellerId = sellerId;
	}

	public ProductStatus getStatus() {
		return status;
	}

	public void setStatus(ProductStatus status) {
		this.status = status;
	}
}
