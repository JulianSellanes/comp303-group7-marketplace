/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { getCustomers } from '../../api/customers.js'
import { getOrders, getOrdersByCustomer } from '../../api/orders.js'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatDate, formatMoney } from '../../format.js'

// Lists newest orders first and optionally filters them by customer.
function OrderList() {
  const location = useLocation(); const [orders, setOrders] = useState(null); const [customers, setCustomers] = useState([]); const [customerId, setCustomerId] = useState(''); const [error, setError] = useState(''); const message = location.state?.message ?? ''
  useEffect(() => { getCustomers().then(setCustomers).catch((err) => setError(err.message)); getOrders().then(setOrders).catch((err) => setError(err.message)) }, [])
  async function filter(value) { setCustomerId(value); setError(''); try { setOrders(value ? await getOrdersByCustomer(value) : await getOrders()) } catch (err) { setError(err.message); setOrders([]) } }
  return <main className="page"><div className="card"><div className="card-title"><h1>Orders</h1><Link className="btn" to="/orders/new">Place order</Link></div><Message text={message} /><Message type="error" text={error} />
    <div className="field filter"><label htmlFor="customerFilter">Filter by customer</label><select id="customerFilter" value={customerId} onChange={(e) => filter(e.target.value)}><option value="">All customers</option>{customers.map((c) => <option key={c.customerId} value={c.customerId}>{c.firstName} {c.lastName} (#{c.customerId})</option>)}</select></div>
    {orders === null && !error && <p className="loading">Loading...</p>}{orders && <div className="table-wrap"><table><thead><tr><th>ID</th><th>Customer</th><th>Date</th><th>Status</th><th>Total</th><th></th></tr></thead><tbody>{orders.map((o) => { const c = customers.find((customer) => customer.customerId === o.customerId); return <tr key={o.orderId}><td>{o.orderId}</td><td>{c ? `${c.firstName} ${c.lastName}` : `#${o.customerId}`}</td><td>{formatDate(o.orderDate)}</td><td><StatusBadge status={o.status} /></td><td>{formatMoney(o.totalAmount)}</td><td><Link className="btn btn-small" to={`/orders/${o.orderId}`}>View</Link></td></tr>})}{!orders.length && <tr><td colSpan="6" className="empty">No orders found.</td></tr>}</tbody></table></div>}
  </div></main>
}
export default OrderList
