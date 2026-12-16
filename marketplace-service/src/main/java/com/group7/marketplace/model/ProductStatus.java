/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.model;

/** Product status. {@code ProductService.applyStockStatus} keeps it in line with the stock. */
public enum ProductStatus {

	AVAILABLE,
	OUT_OF_STOCK,
	DISCONTINUED
}
