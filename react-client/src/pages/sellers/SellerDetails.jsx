/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { getProductsBySeller } from '../../api/products.js'
import { deleteSeller, getSeller } from '../../api/sellers.js'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatDate, formatMoney } from '../../format.js'

// /sellers/:id: every field of one seller, and the products they sell
function SellerDetails() {
  const { id } = useParams()
  const location = useLocation()
  const navigate = useNavigate()
  const [seller, setSeller] = useState(null)
  const [products, setProducts] = useState(null)
  // A message from the page before, such as "Seller 4 saved."
  const [message, setMessage] = useState(location.state?.message ?? '')
  const [error, setError] = useState('')

  // Loads the seller and their products
  useEffect(() => {
    getSeller(id)
      .then((data) => setSeller(data))
      .catch((err) => setError(err.message))
    getProductsBySeller(id)
      .then((data) => setProducts(data))
      .catch((err) => setError(err.message))
  }, [id])

  // Asks first, then deletes the seller and goes back to the list with a message
  async function handleDelete() {
    if (!window.confirm(`Delete seller ${seller.sellerId}?`)) {
      return
    }
    try {
      await deleteSeller(seller.sellerId)
      navigate('/sellers', { state: { message: `Seller ${seller.sellerId} deleted.` } })
    } catch (err) {
      // Such as "Seller 4 still has 1 product. Delete it first."
      setError(err.message)
      setMessage('')
    }
  }

  // Until the seller arrives: "Loading...", or the error, such as "Seller 99 was not found."
  if (seller === null) {
    return (
      <main className="page">
        <div className="card narrow">
          <Message type="error" text={error} />
          {!error && <p className="loading">Loading...</p>}
          <div className="buttons">
            <Link className="btn btn-secondary" to="/sellers">Back to sellers</Link>
          </div>
        </div>
      </main>
    )
  }

  return (
    <main className="page">
      <div className="card narrow">
        <div className="card-title">
          <h1>{seller.businessName}</h1>
          <div className="title-buttons">
            <Link className="btn btn-secondary" to={`/sellers/${seller.sellerId}/edit`}>Edit</Link>
            <button type="button" className="btn btn-danger" onClick={handleDelete}>Delete</button>
          </div>
        </div>
        <Message text={message} />
        <Message type="error" text={error} />

        <dl className="details">
          <dt>Seller ID</dt>
          <dd>{seller.sellerId}</dd>
          <dt>Seller name</dt>
          <dd>{seller.sellerName}</dd>
          <dt>Business name</dt>
          <dd>{seller.businessName}</dd>
          <dt>Email</dt>
          <dd>{seller.email}</dd>
          <dt>Phone</dt>
          <dd>{seller.phone}</dd>
          <dt>Business address</dt>
          <dd>{seller.businessAddress}</dd>
          <dt>Registration date</dt>
          <dd>{formatDate(seller.registrationDate)}</dd>
          <dt>Status</dt>
          <dd><StatusBadge status={seller.status} /></dd>
        </dl>

        <h2>Products</h2>
        {products === null && !error && <p className="loading">Loading...</p>}
        {products !== null && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Product</th>
                  <th>Category</th>
                  <th className="number">Price</th>
                  <th className="number">Stock</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {products.map((product) => (
                  <tr key={product.productId}>
                    <td>{product.productId}</td>
                    <td>{product.productName}</td>
                    <td>{product.category}</td>
                    <td className="number">{formatMoney(product.price)}</td>
                    <td className="number">{product.quantityAvailable}</td>
                    <td><StatusBadge status={product.status} /></td>
                    <td className="actions">
                      <Link className="btn btn-small" to={`/products/${product.productId}`}>View</Link>
                    </td>
                  </tr>
                ))}
                {products.length === 0 && (
                  <tr>
                    <td colSpan="7" className="empty">This seller has no products.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}

        <div className="buttons">
          <Link className="btn btn-secondary" to="/sellers">Back to sellers</Link>
        </div>
      </div>
    </main>
  )
}

export default SellerDetails
