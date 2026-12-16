/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { deleteProduct, getProduct, updateProduct } from '../../api/products.js'
import { getSeller } from '../../api/sellers.js'
import FieldError from '../../components/FieldError.jsx'
import Message from '../../components/Message.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import { formatMoney, toNumber } from '../../format.js'

// /products/:id: every field of one product, its seller, and a small form for the stock and status
function ProductDetails() {
  const { id } = useParams()
  const location = useLocation()
  const navigate = useNavigate()
  const [product, setProduct] = useState(null)
  const [seller, setSeller] = useState(null)
  // The values in the stock and status form
  const [quantity, setQuantity] = useState('')
  const [status, setStatus] = useState('')
  // A message from the page before, such as "Product 10 saved."
  const [message, setMessage] = useState(location.state?.message ?? '')
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState({})
  const [saving, setSaving] = useState(false)

  // Loads the product, then its seller for the name and the link
  useEffect(() => {
    getProduct(id)
      .then((data) => {
        setProduct(data)
        setQuantity(data.quantityAvailable)
        setStatus(data.status)
        return getSeller(data.sellerId)
      })
      .then((data) => setSeller(data))
      .catch((err) => setError(err.message))
  }, [id])

  // Sends the whole product with the new stock and status, then shows what marketplace-service saved.
  // The server may change the status: 0 units makes it OUT_OF_STOCK, and more than 0 makes it AVAILABLE.
  async function handleStockSubmit(event) {
    event.preventDefault()
    setSaving(true)
    try {
      const saved = await updateProduct(product.productId, {
        ...product,
        quantityAvailable: toNumber(quantity),
        status,
      })
      setProduct(saved)
      setQuantity(saved.quantityAvailable)
      setStatus(saved.status)
      setMessage(`Product ${saved.productId} saved.`)
      setError('')
      setFieldErrors({})
    } catch (err) {
      setError(err.message)
      setFieldErrors(err.errors ?? {})
      setMessage('')
    }
    setSaving(false)
  }

  // Asks first, then deletes the product and goes back to the list with a message
  async function handleDelete() {
    if (!window.confirm(`Delete product ${product.productId}?`)) {
      return
    }
    try {
      await deleteProduct(product.productId)
      navigate('/products', { state: { message: `Product ${product.productId} deleted.` } })
    } catch (err) {
      setError(err.message)
      setMessage('')
    }
  }

  // Until the product arrives: "Loading...", or the error, such as "Product 99 was not found."
  if (product === null) {
    return (
      <main className="page">
        <div className="card narrow">
          <Message type="error" text={error} />
          {!error && <p className="loading">Loading...</p>}
          <div className="buttons">
            <Link className="btn btn-secondary" to="/products">Back to products</Link>
          </div>
        </div>
      </main>
    )
  }

  return (
    <main className="page">
      <div className="card narrow">
        <div className="card-title">
          <h1>{product.productName}</h1>
          <div className="title-buttons">
            <Link className="btn btn-secondary" to={`/products/${product.productId}/edit`}>Edit</Link>
            <button type="button" className="btn btn-danger" onClick={handleDelete}>Delete</button>
          </div>
        </div>
        <Message text={message} />
        <Message type="error" text={error} />

        {product.imageUrl ? (
          <img className="product-image" src={product.imageUrl} alt={product.productName} />
        ) : (
          <div className="no-image">No image</div>
        )}

        <dl className="details">
          <dt>Product ID</dt>
          <dd>{product.productId}</dd>
          <dt>Description</dt>
          <dd>{product.description}</dd>
          <dt>Category</dt>
          <dd>{product.category}</dd>
          <dt>Price</dt>
          <dd>{formatMoney(product.price)}</dd>
          <dt>Units in stock</dt>
          <dd>{product.quantityAvailable}</dd>
          <dt>Seller</dt>
          <dd>
            <Link to={`/sellers/${product.sellerId}`}>{seller ? seller.businessName : `Seller ${product.sellerId}`}</Link>
          </dd>
          <dt>Status</dt>
          <dd><StatusBadge status={product.status} /></dd>
        </dl>

        <h2>Stock and status</h2>
        <form onSubmit={handleStockSubmit} noValidate>
          <div className="inline-fields">
            <div className="field">
              <label htmlFor="quantityAvailable">Units in stock</label>
              <input type="number" id="quantityAvailable" min="0" step="1" value={quantity}
                onChange={(event) => setQuantity(event.target.value)} />
              <FieldError text={fieldErrors.quantityAvailable} />
            </div>
            <div className="field">
              <label htmlFor="status">Status</label>
              <select id="status" value={status} onChange={(event) => setStatus(event.target.value)}>
                <option value="AVAILABLE">AVAILABLE</option>
                <option value="OUT_OF_STOCK">OUT_OF_STOCK</option>
                <option value="DISCONTINUED">DISCONTINUED</option>
              </select>
              <FieldError text={fieldErrors.status} />
            </div>
            <button type="submit" className="btn" disabled={saving}>Save stock</button>
          </div>
          <span className="hint">The stock sets AVAILABLE or OUT_OF_STOCK by itself. Only DISCONTINUED stays as chosen.</span>
        </form>

        <div className="buttons">
          <Link className="btn btn-secondary" to="/products">Back to products</Link>
        </div>
      </div>
    </main>
  )
}

export default ProductDetails
