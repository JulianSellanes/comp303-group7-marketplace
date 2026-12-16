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

// /orders: every order, newest first, and a drop-down that shows one customer's orders
function OrderList() {
  const location = useLocation()
  const [orders, setOrders] = useState(null)
  const [customers, setCustomers] = useState([])
  // The customer picked in the drop-down, or '' for all customers
  const [customerId, setCustomerId] = useState('')
  const [error, setError] = useState('')
  // A message from the page before, such as "Order 6 deleted."
  const message = location.state?.message ?? ''

  // Loads the orders, and the customers for the drop-down and the Customer column
  useEffect(() => {
    getOrders()
      .then((data) => setOrders(data))
      .catch((err) => setError(err.message))
    getCustomers()
      .then((data) => setCustomers(data))
      .catch((err) => setError(err.message))
  }, [])

  // Shows the picked customer's orders, or every order for "All customers"
  async function handleCustomerChange(event) {
    const picked = event.target.value
    setCustomerId(picked)
    setOrders(null)
    setError('')
    try {
      setOrders(picked ? await getOrdersByCustomer(picked) : await getOrders())
    } catch (err) {
      setError(err.message)
    }
  }

  // The customer's name for the Customer column, or their ID until the customers arrive
  function customerName(id) {
    const customer = customers.find((c) => c.customerId === id)
    return customer ? `${customer.firstName} ${customer.lastName}` : `Customer ${id}`
  }

  return (
    <main className="page">
      <div className="card">
        <div className="card-title">
          <h1>Orders</h1>
          <Link className="btn" to="/orders/new">Place an order</Link>
        </div>
        <Message text={message} />
        <Message type="error" text={error} />

        <div className="filter">
          <div className="field">
            <label htmlFor="customerId">Customer</label>
            <select id="customerId" value={customerId} onChange={handleCustomerChange}>
              <option value="">All customers</option>
              {customers.map((customer) => (
                <option key={customer.customerId} value={customer.customerId}>
                  {customer.firstName} {customer.lastName}
                </option>
              ))}
            </select>
          </div>
        </div>

        {orders === null && !error && <p className="loading">Loading...</p>}
        {orders !== null && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Order</th>
                  <th>Date</th>
                  <th>Customer</th>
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
                    <td>{customerName(order.customerId)}</td>
                    <td className="number">{formatMoney(order.totalAmount)}</td>
                    <td><StatusBadge status={order.status} /></td>
                    <td className="actions">
                      <Link className="btn btn-small" to={`/orders/${order.orderId}`}>View</Link>
                    </td>
                  </tr>
                ))}
                {orders.length === 0 && (
                  <tr>
                    <td colSpan="6" className="empty">
                      {customerId ? 'This customer has no orders yet.' : 'There are no orders yet.'}
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </main>
  )
}

export default OrderList
