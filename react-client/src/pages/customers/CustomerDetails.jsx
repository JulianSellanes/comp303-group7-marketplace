/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
import { useEffect, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router-dom'
import { getCustomer } from '../../api/customers.js'
import { getOrdersByCustomer } from '../../api/orders.js'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatDate, formatMoney } from '../../format.js'

// Shows the customer profile and their order history.
function CustomerDetails() {
  const { id } = useParams(); const location = useLocation()
  const [customer, setCustomer] = useState(null); const [orders, setOrders] = useState(null); const [error, setError] = useState('')
  useEffect(() => {
    getCustomer(id).then(setCustomer).catch((err) => setError(err.message))
    getOrdersByCustomer(id).then(setOrders).catch((err) => setError(err.message))
  }, [id])
  if (!customer) return <main className="page"><div className="card"><Message text={location.state?.message} /><Message type="error" text={error} />{!error && <p className="loading">Loading...</p>}<Link className="btn btn-secondary" to="/customers">Back to customers</Link></div></main>
  return <main className="page"><div className="card"><Message text={location.state?.message} /><Message type="error" text={error} /><div className="card-title"><h1>{customer.firstName} {customer.lastName}</h1><Link className="btn btn-secondary" to={`/customers/${id}/edit`}>Edit</Link></div>
    <dl className="details"><dt>Customer ID</dt><dd>{customer.customerId}</dd><dt>Email</dt><dd>{customer.email}</dd><dt>Phone</dt><dd>{customer.phone}</dd><dt>Shipping address</dt><dd>{customer.shippingAddress}</dd><dt>City</dt><dd>{customer.city}</dd><dt>Country</dt><dd>{customer.country || '-'}</dd></dl>
    <h2>Order history</h2>{orders === null && !error && <p className="loading">Loading...</p>}{orders && <div className="table-wrap"><table><thead><tr><th>Order</th><th>Date</th><th>Status</th><th>Total</th><th></th></tr></thead><tbody>{orders.map((o) => <tr key={o.orderId}><td>{o.orderId}</td><td>{formatDate(o.orderDate)}</td><td><StatusBadge status={o.status} /></td><td>{formatMoney(o.totalAmount)}</td><td><Link className="btn btn-small" to={`/orders/${o.orderId}`}>View</Link></td></tr>)}{!orders.length && <tr><td colSpan="5" className="empty">No orders for this customer.</td></tr>}</tbody></table></div>}
    <div className="buttons"><Link className="btn btn-secondary" to="/customers">Back to customers</Link></div>
  </div></main>
}
export default CustomerDetails
