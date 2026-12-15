/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.model;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
@Document(collection="orders")
@JsonPropertyOrder({"orderId","customerId","items","totalAmount","orderDate","shippingAddress","status"})
public class CustomerOrder {
 @Id private Integer orderId;
 @NotNull(message="Customer ID is required.") private Integer customerId;
 @NotEmpty(message="At least one order item is required.") @Valid private List<OrderItem> items=new ArrayList<>();
 private Double totalAmount;
 private LocalDateTime orderDate;
 private String shippingAddress;
 private OrderStatus status=OrderStatus.PLACED;
 public CustomerOrder() {}
    // Getters and setters.
 public Integer getOrderId(){return orderId;} public void setOrderId(Integer v){orderId=v;}
    // Getters and setters.
 public Integer getCustomerId(){return customerId;} public void setCustomerId(Integer v){customerId=v;}
    // Getters and setters.
 public List<OrderItem> getItems(){return items;} public void setItems(List<OrderItem> v){items=v;}
    // Getters and setters.
 public Double getTotalAmount(){return totalAmount;} public void setTotalAmount(Double v){totalAmount=v;}
    // Getters and setters.
 public LocalDateTime getOrderDate(){return orderDate;} public void setOrderDate(LocalDateTime v){orderDate=v;}
    // Getters and setters.
 public String getShippingAddress(){return shippingAddress;} public void setShippingAddress(String v){shippingAddress=v;}
    // Getters and setters.
 public OrderStatus getStatus(){return status;} public void setStatus(OrderStatus v){status=v;}
}
