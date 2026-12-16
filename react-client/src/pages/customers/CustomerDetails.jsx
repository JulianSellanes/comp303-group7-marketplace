/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { deleteCustomer, getCustomer } from '../../api/customers.js'
import { getOrdersByCustomer } from '../../api/orders.js'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatDate, formatMoney } from '../../format.js'

// /customers/:id: one customer's profile and their orders
function CustomerDetails() {
  const { id } = useParams()
  const location = useLocation()
  const navigate = useNavigate()
  const [customer, setCustomer] = useState(null)
  const [orders, setOrders] = useState(null)
  // A message from the page before, such as "Customer 5 saved."
  const [message, setMessage] = useState(location.state?.message ?? '')
  const [error, setError] = useState('')

  // Loads the customer and their orders, newest first
  useEffect(() => {
    getCustomer(id)
      .then((data) => setCustomer(data))
      .catch((err) => setError(err.message))
    getOrdersByCustomer(id)
      .then((data) => setOrders(data))
      .catch((err) => setError(err.message))
  }, [id])

  // Asks first, then deletes the customer and goes back to the list with a message
  async function handleDelete() {
    if (!window.confirm(`Delete customer ${customer.customerId}?`)) {
      return
    }
    try {
      await deleteCustomer(customer.customerId)
      navigate('/customers', { state: { message: `Customer ${customer.customerId} deleted.` } })
    } catch (err) {
      // Such as "Customer 5 has 2 orders, so it cannot be deleted."
      setError(err.message)
      setMessage('')
    }
  }

  // Until the customer arrives: "Loading...", or the error, such as "Customer 99 was not found."
  if (customer === null) {
    return (
      <main className="page">
        <div className="card narrow">
          <Message type="error" text={error} />
          {!error && <p className="loading">Loading...</p>}
          <div className="buttons">
            <Link className="btn btn-secondary" to="/customers">Back to customers</Link>
          </div>
        </div>
      </main>
    )
  }

  return (
    <main className="page">
      <div className="card narrow">
        <div className="card-title">
          <h1>{customer.firstName} {customer.lastName}</h1>
          <div className="title-buttons">
            <Link className="btn btn-secondary" to={`/customers/${customer.customerId}/edit`}>Edit</Link>
            <button type="button" className="btn btn-danger" onClick={handleDelete}>Delete</button>
          </div>
        </div>
        <Message text={message} />
        <Message type="error" text={error} />

        <dl className="details">
          <dt>Customer ID</dt>
          <dd>{customer.customerId}</dd>
          <dt>Email</dt>
          <dd>{customer.email}</dd>
          <dt>Phone</dt>
          <dd>{customer.phone}</dd>
          <dt>Shipping address</dt>
          <dd>{customer.shippingAddress}</dd>
          <dt>City</dt>
          <dd>{customer.city}</dd>
          <dt>Country</dt>
          <dd>{customer.country || '-'}</dd>
        </dl>

        <h2>Orders</h2>
        {orders === null && !error && <p className="loading">Loading...</p>}
        {orders !== null && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Order</th>
                  <th>Date</th>
                  <th className="number">Total</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {orders.map((order) => (
                  <tr key={order.orderId}>
                    <td>{order.orderId}</td>
                    <td>{formatDate(order.orderDate)}</td>
                    <td className="number">{formatMoney(order.totalAmount)}</td>
                    <td><StatusBadge status={order.status} /></td>
                    <td className="actions">
                      <Link className="btn btn-small" to={`/orders/${order.orderId}`}>View</Link>
                    </td>
                  </tr>
                ))}
                {orders.length === 0 && (
                  <tr>
                    <td colSpan="5" className="empty">This customer has no orders yet.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}

        <div className="buttons">
          {/* Place Order opens with this customer picked */}
          <Link className="btn" to={`/orders/new?customerId=${customer.customerId}`}>Place an order</Link>
          <Link className="btn btn-secondary" to="/customers">Back to customers</Link>
        </div>
      </div>
    </main>
  )
}

export default CustomerDetails
