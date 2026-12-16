/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { CATEGORIES, getProducts, searchProducts } from '../../api/products.js'
import { getSellers } from '../../api/sellers.js'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatMoney } from '../../format.js'

// /products: a search form, an "Available only" box, and a card for each product
function ProductList() {
  const location = useLocation()
  const [products, setProducts] = useState(null)
  // Each seller's business name by seller ID, for the cards
  const [sellerNames, setSellerNames] = useState({})
  const [name, setName] = useState('')
  const [category, setCategory] = useState('')
  const [availableOnly, setAvailableOnly] = useState(false)
  // A message from the page before, such as "Product 10 deleted."
  const [message, setMessage] = useState(location.state?.message ?? '')
  const [error, setError] = useState('')

  // Loads every product, and the sellers for the names on the cards
  useEffect(() => {
    getProducts()
      .then((data) => setProducts(data))
      .catch((err) => setError(err.message))
    getSellers()
      .then((data) => setSellerNames(Object.fromEntries(data.map((seller) => [seller.sellerId, seller.businessName]))))
      .catch((err) => setError(err.message))
  }, [])

  // Shows only the products that match the name box, the category, or both
  async function handleSearch(event) {
    event.preventDefault()
    try {
      setProducts(await searchProducts(name, category))
      setMessage('')
      setError('')
    } catch (err) {
      setError(err.message)
    }
  }

  // Empties the search and shows every product again
  async function handleClear() {
    setName('')
    setCategory('')
    setAvailableOnly(false)
    try {
      setProducts(await getProducts())
      setMessage('')
      setError('')
    } catch (err) {
      setError(err.message)
    }
  }

  // The cards to show: every product found, or only the AVAILABLE ones when the box is ticked
  const shown = (products ?? []).filter((product) => !availableOnly || product.status === 'AVAILABLE')

  return (
    <main className="page">
      <div className="card">
        <div className="card-title">
          <h1>Products</h1>
          <Link className="btn" to="/products/new">Add product</Link>
        </div>
        <Message text={message} />
        <Message type="error" text={error} />

        {/* Search by part of the name, by category, or both */}
        <form className="filter" onSubmit={handleSearch}>
          <div className="field">
            <label htmlFor="name">Name</label>
            <input type="text" id="name" value={name} placeholder="ex: mouse"
              onChange={(event) => setName(event.target.value)} />
          </div>
          <div className="field">
            <label htmlFor="category">Category</label>
            <select id="category" value={category} onChange={(event) => setCategory(event.target.value)}>
              <option value="">All categories</option>
              {CATEGORIES.map((c) => (
                <option key={c} value={c}>{c}</option>
              ))}
            </select>
          </div>
          <button type="submit" className="btn">Search</button>
          <button type="button" className="btn btn-secondary" onClick={handleClear}>Clear</button>
          <label className="checkbox">
            <input type="checkbox" checked={availableOnly} onChange={(event) => setAvailableOnly(event.target.checked)} />
            Available only
          </label>
        </form>

        {products === null && !error && <p className="loading">Loading...</p>}
        {products !== null && shown.length === 0 && <p className="note">No products match.</p>}

        <div className="product-grid">
          {shown.map((product) => (
            <div className="product-card" key={product.productId}>
              {product.imageUrl ? (
                <img className="card-image" src={product.imageUrl} alt={product.productName} />
              ) : (
                <div className="card-no-image">No image</div>
              )}
              <div className="product-card-body">
                <h3>{product.productName}</h3>
                <span className="muted">{product.category}</span>
                <span className="price">{formatMoney(product.price)}</span>
                <span>Stock: {product.quantityAvailable}</span>
                <span className="muted">Sold by {sellerNames[product.sellerId] ?? `seller ${product.sellerId}`}</span>
                <div className="product-card-footer">
                  <StatusBadge status={product.status} />
                  <Link className="btn btn-small" to={`/products/${product.productId}`}>View</Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </main>
  )
}

export default ProductList
