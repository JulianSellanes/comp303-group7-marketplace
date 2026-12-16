/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { deleteCustomer, getCustomers } from '../../api/customers.js'
import Message from '../../components/Message.jsx'

// /customers: a table with every customer, and View, Edit and Delete on each row
function CustomerList() {
  const location = useLocation()
  const [customers, setCustomers] = useState(null)
  // A message from the page before, such as "Customer 5 deleted."
  const [message, setMessage] = useState(location.state?.message ?? '')
  const [error, setError] = useState('')

  // Loads the customers once, when the page opens
  useEffect(() => {
    getCustomers()
      .then((data) => setCustomers(data))
      .catch((err) => setError(err.message))
  }, [])

  // Asks first, then deletes the customer and takes their row out of the table
  async function handleDelete(customerId) {
    if (!window.confirm(`Delete customer ${customerId}?`)) {
      return
    }
    try {
      await deleteCustomer(customerId)
      setCustomers((current) => current.filter((customer) => customer.customerId !== customerId))
      setMessage(`Customer ${customerId} deleted.`)
      setError('')
    } catch (err) {
      // Such as "Customer 5 has 2 orders, so it cannot be deleted."
      setError(err.message)
      setMessage('')
    }
  }

  return (
    <main className="page">
      <div className="card">
        <div className="card-title">
          <h1>Customers</h1>
          <Link className="btn" to="/customers/new">Register customer</Link>
        </div>
        <Message text={message} />
        <Message type="error" text={error} />

        {customers === null && !error && <p className="loading">Loading...</p>}
        {customers !== null && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Phone</th>
                  <th>City</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {customers.map((customer) => (
                  <tr key={customer.customerId}>
                    <td>{customer.customerId}</td>
                    <td>{customer.firstName} {customer.lastName}</td>
                    <td>{customer.email}</td>
                    <td>{customer.phone}</td>
                    <td>{customer.city}</td>
                    <td className="actions">
                      <Link className="btn btn-small" to={`/customers/${customer.customerId}`}>View</Link>
                      <Link className="btn btn-small btn-secondary" to={`/customers/${customer.customerId}/edit`}>Edit</Link>
                      <button type="button" className="btn btn-small btn-danger" onClick={() => handleDelete(customer.customerId)}>
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
                {customers.length === 0 && (
                  <tr>
                    <td colSpan="6" className="empty">There are no customers yet.</td>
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

export default CustomerList
