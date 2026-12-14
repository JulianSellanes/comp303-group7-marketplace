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

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** A customer, saved in the customers collection. */
@Document(collection = "customers")
@JsonPropertyOrder({ "customerId", "firstName", "lastName", "email", "phone", "shippingAddress", "city",
		"country" })
public class Customer {

	@Id
	private Integer customerId;

	@NotBlank(message = "First name is required.")
	private String firstName;

	@NotBlank(message = "Last name is required.")
	private String lastName;

	@NotBlank(message = "Email is required.")
	@Email(message = "Email is not a valid address.")
	private String email;

	// ^$| skips empty values, which @NotBlank reports
	@NotBlank(message = "Phone is required.")
	@Pattern(regexp = "^$|[0-9 +()-]{7,20}", message = "Phone must be 7 to 20 characters: digits, spaces, +, -, ( and ).")
	private String phone;

	@NotBlank(message = "Shipping address is required.")
	private String shippingAddress;

	@NotBlank(message = "City is required.")
	private String city;

	// Optional
	private String country;

	/** Empty constructor for Spring and Jackson. */
	public Customer() {
	}

	// Getters and setters

	public Integer getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Integer customerId) {
		this.customerId = customerId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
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

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}
}
