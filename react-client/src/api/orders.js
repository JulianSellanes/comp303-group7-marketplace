/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
import { request } from './client.js'

// Returns all orders, newest first.
export function getOrders() { return request('/orders') }
// Returns one order by ID.
export function getOrder(id) { return request(`/orders/${id}`) }
// Returns a customer's orders, newest first.
export function getOrdersByCustomer(customerId) { return request(`/orders/customer/${customerId}`) }
// Places an order and returns the server-calculated order.
export function placeOrder(order) { return request('/orders', { method: 'POST', body: order }) }
// Changes the shipping address of an order.
export function updateOrderAddress(id, shippingAddress) { return request(`/orders/${id}`, { method: 'PUT', body: { shippingAddress } }) }
// Advances an order by one status.
export function updateOrderStatus(id, status) { return request(`/orders/${id}/status`, { method: 'PATCH', body: { status } }) }
// Cancels an eligible order and restores its stock on the server.
export function cancelOrder(id) { return request(`/orders/${id}/cancel`, { method: 'PATCH' }) }
// Deletes an order the server permits deleting.
export function deleteOrder(id) { return request(`/orders/${id}`, { method: 'DELETE' }) }
