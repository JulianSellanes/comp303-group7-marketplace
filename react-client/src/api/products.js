/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { request } from './client.js'

// The categories marketplace-service accepts, for the drop-downs
export const CATEGORIES = ['Electronics', 'Clothing', 'Books', 'Home', 'Sports', 'Toys']

// Every product
export function getProducts() {
  return request('/products')
}

// One product by ID, or a 404 error
export function getProduct(id) {
  return request(`/products/${id}`)
}

// The products of one seller
export function getProductsBySeller(sellerId) {
  return request(`/products/seller/${sellerId}`)
}

// The products whose name contains the text, in the category, or both. Empty values stay out of the URL.
export function searchProducts(name, category) {
  const params = new URLSearchParams()
  if (name) {
    params.append('name', name)
  }
  if (category) {
    params.append('category', category)
  }
  return request(`/products/search?${params}`)
}

// Adds a product for an ACTIVE seller and returns it with its new ID
export function createProduct(product) {
  return request('/products', { method: 'POST', body: product })
}

// Replaces a product's data and returns the saved product, whose status may have changed with the stock
export function updateProduct(id, product) {
  return request(`/products/${id}`, { method: 'PUT', body: product })
}

// Deletes a product. Old orders keep their own copy of it.
export function deleteProduct(id) {
  return request(`/products/${id}`, { method: 'DELETE' })
}
