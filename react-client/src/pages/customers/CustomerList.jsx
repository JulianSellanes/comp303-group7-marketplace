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

// Shows customers and their profile actions.
function CustomerList() {
  const location = useLocation()
  const [customers, setCustomers] = useState(null)
  const [message, setMessage] = useState(location.state?.message ?? '')
  const [error, setError] = useState('')
  useEffect(() => { getCustomers().then(setCustomers).catch((err) => setError(err.message)) }, [])
  // Confirms before deleting and preserves server conflicts such as customers with orders.
  async function handleDelete(id) {
    if (!window.confirm(`Delete customer ${id}?`)) return
    try {
      await deleteCustomer(id)
      setCustomers((rows) => rows.filter((customer) => customer.customerId !== id))
      setMessage(`Customer ${id} deleted.`)
      setError('')
    } catch (err) { setError(err.message); setMessage('') }
  }
  return <main className="page"><div className="card"><div className="card-title"><h1>Customers</h1><Link className="btn" to="/customers/new">Register customer</Link></div>
    <Message text={message} /><Message type="error" text={error} />
    {customers === null && !error && <p className="loading">Loading...</p>}
    {customers && <div className="table-wrap"><table><thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>City</th><th></th></tr></thead><tbody>
      {customers.map((c) => <tr key={c.customerId}><td>{c.customerId}</td><td>{c.firstName} {c.lastName}</td><td>{c.email}</td><td>{c.phone}</td><td>{c.city}</td><td className="actions"><Link className="btn btn-small" to={`/customers/${c.customerId}`}>View</Link><Link className="btn btn-small btn-secondary" to={`/customers/${c.customerId}/edit`}>Edit</Link><button className="btn btn-small btn-danger" onClick={() => handleDelete(c.customerId)}>Delete</button></td></tr>)}
      {!customers.length && <tr><td colSpan="6" className="empty">There are no customers yet.</td></tr>}
    </tbody></table></div>}</div></main>
}
export default CustomerList
