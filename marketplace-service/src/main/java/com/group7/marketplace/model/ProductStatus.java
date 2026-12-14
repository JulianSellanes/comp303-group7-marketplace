/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.model;

/** Product status. {@code ProductService.applyStockStatus} keeps it in line with the stock. */
public enum ProductStatus {

	AVAILABLE,
	OUT_OF_STOCK,
	DISCONTINUED
}
