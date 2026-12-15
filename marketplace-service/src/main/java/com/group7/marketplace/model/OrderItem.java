/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.model;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
@JsonPropertyOrder({"productId","productName","unitPrice","quantity","subtotal"})
public class OrderItem {
 @NotNull(message="Product ID is required.") private Integer productId;
 private String productName;
 private Double unitPrice;
 @NotNull(message="Quantity is required.") @Positive(message="Quantity must be greater than zero.") private Integer quantity;
 private Double subtotal;
 public OrderItem() {}
    // Getters and setters.
 public Integer getProductId(){return productId;} public void setProductId(Integer v){productId=v;}
    // Getters and setters.
 public String getProductName(){return productName;} public void setProductName(String v){productName=v;}
    // Getters and setters.
 public Double getUnitPrice(){return unitPrice;} public void setUnitPrice(Double v){unitPrice=v;}
    // Getters and setters.
 public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
    // Getters and setters.
 public Double getSubtotal(){return subtotal;} public void setSubtotal(Double v){subtotal=v;}
}
