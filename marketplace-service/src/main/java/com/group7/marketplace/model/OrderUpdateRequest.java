/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.model;
import jakarta.validation.constraints.NotBlank;
    // Getters and setters.
public class OrderUpdateRequest { @NotBlank(message="Shipping address is required.") private String shippingAddress; public OrderUpdateRequest(){} public String getShippingAddress(){return shippingAddress;} public void setShippingAddress(String v){shippingAddress=v;} }
