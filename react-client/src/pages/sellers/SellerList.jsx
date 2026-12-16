/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { deleteSeller, getSellers } from '../../api/sellers.js'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'

// /sellers: a table with every seller, and View, Edit and Delete on each row
function SellerList() {
  const location = useLocation()
  const [sellers, setSellers] = useState(null)
  // A message from the page before, such as "Seller 4 deleted."
  const [message, setMessage] = useState(location.state?.message ?? '')
  const [error, setError] = useState('')

  // Loads the sellers once, when the page opens
  useEffect(() => {
    getSellers()
      .then((data) => setSellers(data))
      .catch((err) => setError(err.message))
  }, [])

  // Asks first, then deletes the seller and takes its row out of the table
  async function handleDelete(sellerId) {
    if (!window.confirm(`Delete seller ${sellerId}?`)) {
      return
    }
    try {
      await deleteSeller(sellerId)
      setSellers((current) => current.filter((seller) => seller.sellerId !== sellerId))
      setMessage(`Seller ${sellerId} deleted.`)
      setError('')
    } catch (err) {
      // Such as "Seller 4 still has 1 product. Delete it first."
      setError(err.message)
      setMessage('')
    }
  }

  return (
    <main className="page">
      <div className="card">
        <div className="card-title">
          <h1>Sellers</h1>
          <Link className="btn" to="/sellers/new">Add seller</Link>
        </div>
        <Message text={message} />
        <Message type="error" text={error} />

        {sellers === null && !error && <p className="loading">Loading...</p>}
        {sellers !== null && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Seller</th>
                  <th>Business</th>
                  <th>Email</th>
                  <th>Phone</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {sellers.map((seller) => (
                  <tr key={seller.sellerId}>
                    <td>{seller.sellerId}</td>
                    <td>{seller.sellerName}</td>
                    <td>{seller.businessName}</td>
                    <td>{seller.email}</td>
                    <td>{seller.phone}</td>
                    <td><StatusBadge status={seller.status} /></td>
                    <td className="actions">
                      <Link className="btn btn-small" to={`/sellers/${seller.sellerId}`}>View</Link>
                      <Link className="btn btn-small btn-secondary" to={`/sellers/${seller.sellerId}/edit`}>Edit</Link>
                      <button type="button" className="btn btn-small btn-danger" onClick={() => handleDelete(seller.sellerId)}>
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
                {sellers.length === 0 && (
                  <tr>
                    <td colSpan="7" className="empty">There are no sellers yet.</td>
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

export default SellerList
