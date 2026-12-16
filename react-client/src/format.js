/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

// Helpers that turn the server's numbers and dates into text, and form text back into numbers

// Shows an amount as dollars with two decimals, such as $34.50, or "-" when there is none
export function formatMoney(amount) {
  if (amount === null || amount === undefined) {
    return '-'
  }
  return Number(amount).toLocaleString('en-US', { style: 'currency', currency: 'USD' })
}

// Shows 2026-12-08T14:30:00 as 2026-12-08 14:30, and a plain date such as 2026-09-15 as it is
export function formatDate(value) {
  if (!value) {
    return '-'
  }
  return value.replace('T', ' ').slice(0, 16)
}

// Turns what a number box or drop-down holds into a number, or null when it is empty, so the server says "is required"
export function toNumber(text) {
  if (text === '' || text === null || text === undefined) {
    return null
  }
  return Number(text)
}
