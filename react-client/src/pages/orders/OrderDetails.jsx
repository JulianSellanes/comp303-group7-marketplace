/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { getOrder, updateOrderAddress, updateOrderStatus, cancelOrder, deleteOrder } from '../../api/orders.js'
import { getCustomer } from '../../api/customers.js'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatDate, formatMoney } from '../../format.js'

const NEXT = { PLACED: 'PROCESSING', PROCESSING: 'SHIPPED', SHIPPED: 'DELIVERED' }
// Shows an order and the actions currently allowed by its status.
function OrderDetails() {
  const { id } = useParams(); const location = useLocation(); const navigate = useNavigate()
  const [order, setOrder] = useState(null); const [customer, setCustomer] = useState(null); const [address, setAddress] = useState(''); const [editing, setEditing] = useState(false)
  const [message, setMessage] = useState(location.state?.message ?? ''); const [error, setError] = useState(''); const [busy, setBusy] = useState(false)
  useEffect(() => { getOrder(id).then((data) => { setOrder(data); setAddress(data.shippingAddress ?? ''); return getCustomer(data.customerId) }).then(setCustomer).catch((err) => setError(err.message)) }, [id])
  async function act(action, success) { setBusy(true); setError(''); try { const saved = await action(); if (saved) setOrder(saved); setMessage(success); setEditing(false) } catch (err) { setError(err.message) } finally { setBusy(false) } }
  async function remove() { if (!window.confirm(`Delete order ${id}?`)) return; try { await deleteOrder(id); navigate('/orders', { state: { message: `Order ${id} deleted.` } }) } catch (err) { setError(err.message) } }
  if (!order) return <main className="page"><div className="card"><Message type="error" text={error} />{!error && <p className="loading">Loading...</p>}<Link className="btn btn-secondary" to="/orders">Back to orders</Link></div></main>
  return <main className="page"><div className="card"><div className="card-title"><h1>Order {order.orderId}</h1><StatusBadge status={order.status} /></div><Message text={message} /><Message type="error" text={error} />
    <dl className="details"><dt>Customer</dt><dd>{customer ? <Link to={`/customers/${customer.customerId}`}>{customer.firstName} {customer.lastName} (#{customer.customerId})</Link> : `#${order.customerId}`}</dd><dt>Date</dt><dd>{formatDate(order.orderDate)}</dd><dt>Status</dt><dd><StatusBadge status={order.status} /></dd><dt>Shipping address</dt><dd>{order.shippingAddress || '-'}</dd></dl>
    {editing && <form className="form" onSubmit={(e) => { e.preventDefault(); act(() => updateOrderAddress(id, address), 'Shipping address saved.') }}><div className="field"><label htmlFor="address">Shipping address</label><textarea id="address" value={address} onChange={(e) => setAddress(e.target.value)} /></div><div className="buttons"><button className="btn" disabled={busy}>Save address</button><button type="button" className="btn btn-secondary" onClick={() => setEditing(false)}>Cancel edit</button></div></form>}
    <h2>Items</h2><div className="table-wrap"><table><thead><tr><th>Product</th><th>Unit price</th><th>Quantity</th><th>Subtotal</th></tr></thead><tbody>{order.items?.map((item, i) => <tr key={`${item.productId}-${i}`}><td>{item.productName} (#{item.productId})</td><td>{formatMoney(item.unitPrice)}</td><td>{item.quantity}</td><td>{formatMoney(item.subtotal)}</td></tr>)}</tbody><tfoot><tr><th colSpan="3">Total</th><th>{formatMoney(order.totalAmount)}</th></tr></tfoot></table></div>
    <div className="buttons">{NEXT[order.status] && <button className="btn" disabled={busy} onClick={() => act(() => updateOrderStatus(id, NEXT[order.status]), `Order advanced to ${NEXT[order.status]}.`)}>Mark {NEXT[order.status].toLowerCase()}</button>}{['PLACED', 'PROCESSING'].includes(order.status) && <button className="btn btn-danger" disabled={busy} onClick={() => { if (window.confirm(`Cancel order ${id}?`)) act(() => cancelOrder(id), `Order ${id} cancelled.`) }}>Cancel order</button>}{['PLACED', 'PROCESSING'].includes(order.status) && <button className="btn btn-secondary" onClick={() => setEditing(!editing)}>Edit address</button>}{['CANCELLED', 'DELIVERED'].includes(order.status) && <button className="btn btn-danger" disabled={busy} onClick={remove}>Delete order</button>}<Link className="btn btn-secondary" to="/orders">Back to orders</Link></div>
  </div></main>
}
export default OrderDetails
