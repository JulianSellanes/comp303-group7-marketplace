/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { createSeller, getSeller, updateSeller } from '../../api/sellers.js'
import FieldError from '../../components/FieldError.jsx'
import Message from '../../components/Message.jsx'

// A new seller's empty form. New sellers start ACTIVE.
const EMPTY_SELLER = {
  sellerName: '',
  businessName: '',
  email: '',
  phone: '',
  businessAddress: '',
  status: 'ACTIVE',
}

// /sellers/new and /sellers/:id/edit: the form to add a seller or change one
function SellerForm() {
  // There is no id on /sellers/new
  const { id } = useParams()
  const navigate = useNavigate()
  const [seller, setSeller] = useState(id ? null : EMPTY_SELLER)
  const [error, setError] = useState('')
  // The server's message for each field, such as { email: "Email is not a valid address." }
  const [fieldErrors, setFieldErrors] = useState({})
  const [saving, setSaving] = useState(false)

  // When editing, loads the seller to fill in the form
  useEffect(() => {
    if (id) {
      getSeller(id)
        .then((data) => setSeller(data))
        .catch((err) => setError(err.message))
    }
  }, [id])

  // Copies what was typed into the seller. Each input's name is the field it changes.
  function handleChange(event) {
    const { name, value } = event.target
    setSeller((current) => ({ ...current, [name]: value }))
  }

  // Sends the seller to api-gateway, then opens the seller's page with a green message
  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    try {
      const saved = id ? await updateSeller(id, seller) : await createSeller(seller)
      navigate(`/sellers/${saved.sellerId}`, { state: { message: `Seller ${saved.sellerId} saved.` } })
    } catch (err) {
      setError(err.message)
      setFieldErrors(err.errors ?? {})
      setSaving(false)
    }
  }

  const title = id ? `Edit seller ${id}` : 'Add a seller'
  const backPath = id ? `/sellers/${id}` : '/sellers'

  // When editing, "Loading..." or the error until the seller arrives
  if (seller === null) {
    return (
      <main className="page">
        <div className="card narrow">
          <h1>{title}</h1>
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
        <h1>{title}</h1>
        <Message type="error" text={error} />

        {/* noValidate leaves every check to the server, so the messages are the same as the REST API's */}
        <form className="form" onSubmit={handleSubmit} noValidate>
          <div className="row">
            <div className="field">
              <label htmlFor="sellerName">Seller name <span className="required">*</span></label>
              <input type="text" id="sellerName" name="sellerName" value={seller.sellerName}
                onChange={handleChange} placeholder="ex: Sofia Martin" />
              <FieldError text={fieldErrors.sellerName} />
            </div>
            <div className="field">
              <label htmlFor="businessName">Business name <span className="required">*</span></label>
              <input type="text" id="businessName" name="businessName" value={seller.businessName}
                onChange={handleChange} placeholder="ex: Maple Tech" />
              <FieldError text={fieldErrors.businessName} />
            </div>
          </div>
          <div className="row">
            <div className="field">
              <label htmlFor="email">Email <span className="required">*</span></label>
              <input type="email" id="email" name="email" value={seller.email}
                onChange={handleChange} placeholder="ex: seller@example.com" />
              <FieldError text={fieldErrors.email} />
            </div>
            <div className="field">
              <label htmlFor="phone">Phone <span className="required">*</span></label>
              <input type="text" id="phone" name="phone" value={seller.phone}
                onChange={handleChange} placeholder="ex: 416-555-0101" />
              <span className="hint">7 to 20 characters: digits, spaces, +, -, ( and )</span>
              <FieldError text={fieldErrors.phone} />
            </div>
          </div>
          <div className="field">
            <label htmlFor="businessAddress">Business address <span className="required">*</span></label>
            <input type="text" id="businessAddress" name="businessAddress" value={seller.businessAddress}
              onChange={handleChange} placeholder="ex: 15 Market St, Toronto" />
            <FieldError text={fieldErrors.businessAddress} />
          </div>
          <div className="field half">
            <label htmlFor="status">Status <span className="required">*</span></label>
            <select id="status" name="status" value={seller.status} onChange={handleChange}>
              <option value="ACTIVE">ACTIVE</option>
              <option value="INACTIVE">INACTIVE</option>
            </select>
            <span className="hint">INACTIVE sellers can't get new products</span>
            <FieldError text={fieldErrors.status} />
          </div>

          <div className="buttons">
            <button type="submit" className="btn" disabled={saving}>Save seller</button>
            <Link className="btn btn-secondary" to={backPath}>Back</Link>
          </div>
        </form>
      </div>
    </main>
  )
}

export default SellerForm
