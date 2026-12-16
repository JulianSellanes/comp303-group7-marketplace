/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.model;

/** Order status. It moves one step at a time from PLACED to DELIVERED, or to CANCELLED by cancelling. */
public enum OrderStatus {

	PLACED,
	PROCESSING,
	SHIPPED,
	DELIVERED,
	CANCELLED;

	/** Returns the next status, or null for DELIVERED and CANCELLED. */
	public OrderStatus next() {
		return switch (this) {
			case PLACED -> PROCESSING;
			case PROCESSING -> SHIPPED;
			case SHIPPED -> DELIVERED;
			case DELIVERED, CANCELLED -> null;
		};
	}

	/** Returns true while the order can be cancelled or get a new address (PLACED or PROCESSING). */
	public boolean canChange() {
		return this == PLACED || this == PROCESSING;
	}
}
