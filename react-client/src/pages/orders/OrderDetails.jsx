/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { getCustomer } from '../../api/customers.js'
import { cancelOrder, deleteOrder, getOrder, updateOrderStatus } from '../../api/orders.js'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatDate, formatMoney } from '../../format.js'

// The status each order moves to next. CANCELLED and DELIVERED orders don't move.
const NEXT_STATUS = {
  PLACED: 'PROCESSING',
  PROCESSING: 'SHIPPED',
  SHIPPED: 'DELIVERED',
}

// /orders/:id: one order, its items, and the buttons its status allows
function OrderDetails() {
  const { id } = useParams()
  const location = useLocation()
  const navigate = useNavigate()
  const [order, setOrder] = useState(null)
  const [customer, setCustomer] = useState(null)
  // A message from the page before, such as "Order 6 placed."
  const [message, setMessage] = useState(location.state?.message ?? '')
  const [error, setError] = useState('')
  // True while a button's request runs, so it can't be sent twice
  const [busy, setBusy] = useState(false)

  // Loads the order, then its customer for the name and the link
  useEffect(() => {
    getOrder(id)
      .then((data) => {
        setOrder(data)
        return getCustomer(data.customerId)
      })
      .then((data) => setCustomer(data))
      .catch((err) => setError(err.message))
  }, [id])

  // Moves the order one step forward and shows what marketplace-service saved
  async function handleNextStatus() {
    setBusy(true)
    try {
      const saved = await updateOrderStatus(order.orderId, NEXT_STATUS[order.status])
      setOrder(saved)
      setMessage(`Order ${saved.orderId} is now ${saved.status}.`)
      setError('')
    } catch (err) {
      // Such as "Order 6 cannot go from PROCESSING to PROCESSING." after a change in another tab
      setError(err.message)
      setMessage('')
    }
    setBusy(false)
  }

  // Asks first, then cancels the order. marketplace-service puts its units back in stock.
  async function handleCancel() {
    if (!window.confirm(`Cancel order ${order.orderId}?`)) {
      return
    }
    setBusy(true)
    try {
      const saved = await cancelOrder(order.orderId)
      setOrder(saved)
      setMessage(`Order ${saved.orderId} cancelled.`)
      setError('')
    } catch (err) {
      // Such as "Order 6 is SHIPPED, so it cannot be cancelled."
      setError(err.message)
      setMessage('')
    }
    setBusy(false)
  }

  // Asks first, then deletes the order and goes back to Orders with a message
  async function handleDelete() {
    if (!window.confirm(`Delete order ${order.orderId}?`)) {
      return
    }
    setBusy(true)
    try {
      await deleteOrder(order.orderId)
      navigate('/orders', { state: { message: `Order ${order.orderId} deleted.` } })
    } catch (err) {
      setError(err.message)
      setMessage('')
      setBusy(false)
    }
  }

  // Until the order arrives: "Loading...", or the error, such as "Order 99 was not found."
  if (order === null) {
    return (
      <main className="page">
        <div className="card narrow">
          <Message type="error" text={error} />
          {!error && <p className="loading">Loading...</p>}
          <div className="buttons">
            <Link className="btn btn-secondary" to="/orders">Back to orders</Link>
          </div>
        </div>
      </main>
    )
  }

  const nextStatus = NEXT_STATUS[order.status]
  // Cancel works until the order ships, and Delete once it's finished
  const canCancel = order.status === 'PLACED' || order.status === 'PROCESSING'
  const canDelete = order.status === 'CANCELLED' || order.status === 'DELIVERED'

  return (
    <main className="page">
      <div className="card narrow">
        <h1>Order {order.orderId}</h1>
        <Message text={message} />
        <Message type="error" text={error} />

        <dl className="details">
          <dt>Customer</dt>
          <dd>
            {customer
              ? <Link to={`/customers/${customer.customerId}`}>{customer.firstName} {customer.lastName}</Link>
              : `Customer ${order.customerId}`}
          </dd>
          <dt>Placed on</dt>
          <dd>{formatDate(order.orderDate)}</dd>
          <dt>Shipping address</dt>
          <dd>{order.shippingAddress}</dd>
          <dt>Status</dt>
          <dd><StatusBadge status={order.status} /></dd>
        </dl>

        <h2>Items</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Product</th>
                <th className="number">Unit price</th>
                <th className="number">Quantity</th>
                <th className="number">Subtotal</th>
              </tr>
            </thead>
            <tbody>
              {order.items.map((item, index) => (
                <tr key={index}>
                  <td>{item.productName}</td>
                  <td className="number">{formatMoney(item.unitPrice)}</td>
                  <td className="number">{item.quantity}</td>
                  <td className="number">{formatMoney(item.subtotal)}</td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <td colSpan="3"><strong>Total</strong></td>
                <td className="number"><strong>{formatMoney(order.totalAmount)}</strong></td>
              </tr>
            </tfoot>
          </table>
        </div>

        {/* Only the buttons this status allows. marketplace-service checks each one again. */}
        <div className="buttons">
          {nextStatus && (
            <button type="button" className="btn" disabled={busy} onClick={handleNextStatus}>
              Move to {nextStatus}
            </button>
          )}
          {canCancel && (
            <button type="button" className="btn btn-danger" disabled={busy} onClick={handleCancel}>
              Cancel order
            </button>
          )}
          {canDelete && (
            <button type="button" className="btn btn-danger" disabled={busy} onClick={handleDelete}>
              Delete order
            </button>
          )}
          <Link className="btn btn-secondary" to="/orders">Back to orders</Link>
        </div>
      </div>
    </main>
  )
}

export default OrderDetails
