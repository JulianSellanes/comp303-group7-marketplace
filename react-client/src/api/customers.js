/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { request } from './client.js'

// Every customer
export function getCustomers() {
  return request('/customers')
}

// One customer by ID, or a 404 error
export function getCustomer(id) {
  return request(`/customers/${id}`)
}

// Registers a customer and returns them with their new ID
export function createCustomer(customer) {
  return request('/customers', { method: 'POST', body: customer })
}

// Replaces a customer's profile and returns the saved customer. The ID stays.
export function updateCustomer(id, customer) {
  return request(`/customers/${id}`, { method: 'PUT', body: customer })
}

// Deletes a customer. A customer who has orders gets a 409 error.
export function deleteCustomer(id) {
  return request(`/customers/${id}`, { method: 'DELETE' })
}
