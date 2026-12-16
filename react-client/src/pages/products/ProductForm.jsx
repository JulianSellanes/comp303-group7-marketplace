/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { CATEGORIES, createProduct, getProduct, updateProduct } from '../../api/products.js'
import { getSellers } from '../../api/sellers.js'
import FieldError from '../../components/FieldError.jsx'
import Message from '../../components/Message.jsx'
import { toNumber } from '../../format.js'

// A new product's empty form
const EMPTY_PRODUCT = {
  productName: '',
  description: '',
  category: '',
  price: '',
  quantityAvailable: '',
  imageUrl: '',
  sellerId: '',
  status: 'AVAILABLE',
}

// /products/new and /products/:id/edit: the form to add a product or change one
function ProductForm() {
  // There is no id on /products/new
  const { id } = useParams()
  const navigate = useNavigate()
  const [product, setProduct] = useState(id ? null : EMPTY_PRODUCT)
  const [sellers, setSellers] = useState([])
  // The product's seller when the form opened. The drop-down keeps it even when INACTIVE.
  const [currentSellerId, setCurrentSellerId] = useState(null)
  const [error, setError] = useState('')
  // The server's message for each field, such as { price: "Price must be more than 0." }
  const [fieldErrors, setFieldErrors] = useState({})
  const [saving, setSaving] = useState(false)

  // Loads the sellers for the drop-down and, when editing, the product to fill in the form
  useEffect(() => {
    getSellers()
      .then((data) => setSellers(data))
      .catch((err) => setError(err.message))
    if (id) {
      getProduct(id)
        .then((data) => {
          // A text box can't hold null, so a product without an image URL gets ''
          setProduct({ ...data, imageUrl: data.imageUrl ?? '' })
          setCurrentSellerId(data.sellerId)
        })
        .catch((err) => setError(err.message))
    }
  }, [id])

  // Copies what was typed or picked into the product. Each input's name is the field it changes.
  function handleChange(event) {
    const { name, value } = event.target
    setProduct((current) => ({ ...current, [name]: value }))
  }

  // Sends the product to api-gateway, then opens the product's page with a green message
  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    // The number boxes and the seller drop-down hold text, so they become numbers, or null when empty
    const body = {
      ...product,
      price: toNumber(product.price),
      quantityAvailable: toNumber(product.quantityAvailable),
      sellerId: toNumber(product.sellerId),
    }
    try {
      const saved = id ? await updateProduct(id, body) : await createProduct(body)
      navigate(`/products/${saved.productId}`, { state: { message: `Product ${saved.productId} saved.` } })
    } catch (err) {
      setError(err.message)
      setFieldErrors(err.errors ?? {})
      setSaving(false)
    }
  }

  // The drop-down's sellers: the ACTIVE ones, plus the product's own seller when editing
  const sellerOptions = sellers.filter((seller) => seller.status === 'ACTIVE' || seller.sellerId === currentSellerId)

  const title = id ? `Edit product ${id}` : 'Add a product'
  const backPath = id ? `/products/${id}` : '/products'

  // When editing, "Loading..." or the error until the product arrives
  if (product === null) {
    return (
      <main className="page">
        <div className="card narrow">
          <h1>{title}</h1>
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
        <h1>{title}</h1>
        <Message type="error" text={error} />

        {/* noValidate leaves every check to the server, so the messages are the same as the REST API's */}
        <form className="form" onSubmit={handleSubmit} noValidate>
          <div className="field">
            <label htmlFor="productName">Product name <span className="required">*</span></label>
            <input type="text" id="productName" name="productName" value={product.productName}
              onChange={handleChange} placeholder="ex: Wireless Mouse" />
            <FieldError text={fieldErrors.productName} />
          </div>
          <div className="field">
            <label htmlFor="description">Description <span className="required">*</span></label>
            <textarea id="description" name="description" rows="3" value={product.description}
              onChange={handleChange}></textarea>
            <span className="hint">At most 500 characters</span>
            <FieldError text={fieldErrors.description} />
          </div>
          <div className="row">
            <div className="field">
              <label htmlFor="category">Category <span className="required">*</span></label>
              <select id="category" name="category" value={product.category} onChange={handleChange}>
                <option value="">Choose a category</option>
                {CATEGORIES.map((category) => (
                  <option key={category} value={category}>{category}</option>
                ))}
              </select>
              <FieldError text={fieldErrors.category} />
            </div>
            <div className="field">
              <label htmlFor="sellerId">Seller <span className="required">*</span></label>
              <select id="sellerId" name="sellerId" value={product.sellerId} onChange={handleChange}>
                <option value="">Choose a seller</option>
                {sellerOptions.map((seller) => (
                  <option key={seller.sellerId} value={seller.sellerId}>
                    {`${seller.businessName}${seller.status === 'INACTIVE' ? ' (INACTIVE)' : ''}`}
                  </option>
                ))}
              </select>
              <span className="hint">Only ACTIVE sellers can get new products</span>
              <FieldError text={fieldErrors.sellerId} />
            </div>
          </div>
          <div className="row">
            <div className="field">
              <label htmlFor="price">Price <span className="required">*</span></label>
              <input type="number" id="price" name="price" step="0.01" min="0" value={product.price}
                onChange={handleChange} placeholder="ex: 24.99" />
              <FieldError text={fieldErrors.price} />
            </div>
            <div className="field">
              <label htmlFor="quantityAvailable">Units in stock <span className="required">*</span></label>
              <input type="number" id="quantityAvailable" name="quantityAvailable" step="1" min="0"
                value={product.quantityAvailable} onChange={handleChange} placeholder="ex: 40" />
              <FieldError text={fieldErrors.quantityAvailable} />
            </div>
          </div>
          <div className="row">
            <div className="field">
              <label htmlFor="imageUrl">Image URL</label>
              <input type="url" id="imageUrl" name="imageUrl" value={product.imageUrl}
                onChange={handleChange} placeholder="https://..." />
              <span className="hint">Optional</span>
              <FieldError text={fieldErrors.imageUrl} />
            </div>
            <div className="field">
              <label htmlFor="status">Status <span className="required">*</span></label>
              <select id="status" name="status" value={product.status} onChange={handleChange}>
                <option value="AVAILABLE">AVAILABLE</option>
                <option value="OUT_OF_STOCK">OUT_OF_STOCK</option>
                <option value="DISCONTINUED">DISCONTINUED</option>
              </select>
              <span className="hint">The stock sets AVAILABLE or OUT_OF_STOCK by itself. Only DISCONTINUED stays as chosen.</span>
              <FieldError text={fieldErrors.status} />
            </div>
          </div>

          <div className="buttons">
            <button type="submit" className="btn" disabled={saving}>Save product</button>
            <Link className="btn btn-secondary" to={backPath}>Back</Link>
          </div>
        </form>
      </div>
    </main>
  )
}

export default ProductForm
