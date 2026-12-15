/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.model;
import jakarta.validation.constraints.NotNull;
    // Getters and setters.
public class OrderStatusRequest { @NotNull(message="Status is required.") private OrderStatus status; public OrderStatusRequest(){} public OrderStatus getStatus(){return status;} public void setStatus(OrderStatus v){status=v;} }
