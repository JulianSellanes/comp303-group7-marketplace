/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** A seller, saved in the sellers collection. */
@Document(collection = "sellers")
@JsonPropertyOrder({ "sellerId", "sellerName", "businessName", "email", "phone", "businessAddress",
		"registrationDate", "status" })
public class Seller {

	@Id
	private Integer sellerId;

	@NotBlank(message = "Seller name is required.")
	private String sellerName;

	@NotBlank(message = "Business name is required.")
	private String businessName;

	@NotBlank(message = "Email is required.")
	@Email(message = "Email is not a valid address.")
	private String email;

	// ^$| skips empty values, which @NotBlank reports
	@NotBlank(message = "Phone is required.")
	@Pattern(regexp = "^$|[0-9 +()-]{7,20}", message = "Phone must be 7 to 20 characters: digits, spaces, +, -, ( and ).")
	private String phone;

	@NotBlank(message = "Business address is required.")
	private String businessAddress;

	private LocalDate registrationDate;

	@NotNull(message = "Status is required.")
	private SellerStatus status = SellerStatus.ACTIVE;

	/** Empty constructor for Spring and Jackson. */
	public Seller() {
	}

	// Getters and setters

	public Integer getSellerId() {
		return sellerId;
	}

	public void setSellerId(Integer sellerId) {
		this.sellerId = sellerId;
	}

	public String getSellerName() {
		return sellerName;
	}

	public void setSellerName(String sellerName) {
		this.sellerName = sellerName;
	}

	public String getBusinessName() {
		return businessName;
	}

	public void setBusinessName(String businessName) {
		this.businessName = businessName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getBusinessAddress() {
		return businessAddress;
	}

	public void setBusinessAddress(String businessAddress) {
		this.businessAddress = businessAddress;
	}

	public LocalDate getRegistrationDate() {
		return registrationDate;
	}

	public void setRegistrationDate(LocalDate registrationDate) {
		this.registrationDate = registrationDate;
	}

	public SellerStatus getStatus() {
		return status;
	}

	public void setStatus(SellerStatus status) {
		this.status = status;
	}
}
