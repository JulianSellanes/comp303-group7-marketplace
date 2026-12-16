/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { request } from './client.js'

// The four counts, the orders per status and the low-stock products, which only api-gateway works out
export function getDashboard() {
  return request('/dashboard')
}
