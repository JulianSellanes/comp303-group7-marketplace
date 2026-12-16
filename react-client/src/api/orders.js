/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { request } from './client.js'

// Every order, newest first
export function getOrders() {
  return request('/orders')
}

// One order by ID, or a 404 error
export function getOrder(id) {
  return request(`/orders/${id}`)
}

// One customer's orders, newest first, or a 404 error when the customer doesn't exist
export function getOrdersByCustomer(customerId) {
  return request(`/orders/customer/${customerId}`)
}

// Places an order and returns it as saved: its ID, PLACED, the prices and the total
export function placeOrder(order) {
  return request('/orders', { method: 'POST', body: order })
}

// Changes an order's shipping address, until the order is past PROCESSING. No page uses it.
export function updateOrderAddress(id, shippingAddress) {
  return request(`/orders/${id}`, { method: 'PUT', body: { shippingAddress } })
}

// Moves an order to the next status, such as PLACED to PROCESSING. Any other move gets a 409 error.
export function updateOrderStatus(id, status) {
  return request(`/orders/${id}/status`, { method: 'PATCH', body: { status } })
}

// Cancels a PLACED or PROCESSING order, and marketplace-service puts its units back in stock
export function cancelOrder(id) {
  return request(`/orders/${id}/cancel`, { method: 'PATCH' })
}

// Deletes a CANCELLED or DELIVERED order. Any other order gets a 409 error.
export function deleteOrder(id) {
  return request(`/orders/${id}`, { method: 'DELETE' })
}
