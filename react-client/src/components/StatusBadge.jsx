/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

// A colored label for a seller, product or order status, such as "Out of stock" for OUT_OF_STOCK
function StatusBadge({ status }) {
  if (!status) {
    return null
  }
  // First letter as it is, the rest in lower case, and spaces instead of underscores
  const label = status.charAt(0) + status.slice(1).toLowerCase().replaceAll('_', ' ')
  return <span className={`badge badge-${status}`}>{label}</span>
}

export default StatusBadge
