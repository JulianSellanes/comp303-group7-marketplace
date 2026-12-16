/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
import { request } from './client.js'

// Returns every customer.
export function getCustomers() { return request('/customers') }
// Returns one customer by ID.
export function getCustomer(id) { return request(`/customers/${id}`) }
// Creates a customer.
export function createCustomer(customer) { return request('/customers', { method: 'POST', body: customer }) }
// Replaces a customer's profile.
export function updateCustomer(id, customer) { return request(`/customers/${id}`, { method: 'PUT', body: customer }) }
// Deletes a customer, or returns the server's conflict if they have orders.
export function deleteCustomer(id) { return request(`/customers/${id}`, { method: 'DELETE' }) }
