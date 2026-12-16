/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { request } from './client.js'

// Every seller
export function getSellers() {
  return request('/sellers')
}

// One seller by ID, or a 404 error
export function getSeller(id) {
  return request(`/sellers/${id}`)
}

// Adds a seller and returns it with its new ID and today's registration date
export function createSeller(seller) {
  return request('/sellers', { method: 'POST', body: seller })
}

// Replaces a seller's data and returns the saved seller. The ID and registration date stay.
export function updateSeller(id, seller) {
  return request(`/sellers/${id}`, { method: 'PUT', body: seller })
}

// Deletes a seller. A seller who still has products gets a 409 error.
export function deleteSeller(id) {
  return request(`/sellers/${id}`, { method: 'DELETE' })
}
