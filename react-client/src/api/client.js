/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

// The only place that knows api-gateway's address. React never calls marketplace-service itself.
export const BASE_URL = 'http://localhost:8082/api'

// Sends a request to api-gateway and returns its JSON answer, or null for 204 No Content.
// For any status outside 200-299 it throws an Error with the server's message, status and field errors.
export async function request(path, options = {}) {
  const { method = 'GET', body } = options
  const headers = { Accept: 'application/json' }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }

  let response
  try {
    response = await fetch(BASE_URL + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    // fetch itself fails when nothing answers on port 8082
    throw new Error('Cannot reach api-gateway on port 8082.')
  }

  if (response.status === 204) {
    return null
  }

  // An answer without a JSON body counts as no data
  const data = await response.json().catch(() => null)

  if (!response.ok) {
    const error = new Error(data?.message ?? `api-gateway answered with status ${response.status}.`)
    error.status = response.status
    // One message per form field, such as { email: "Email is not a valid address." }
    error.errors = data?.errors ?? {}
    throw error
  }
  return data
}
