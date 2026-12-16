/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { createCustomer, getCustomer, updateCustomer } from '../../api/customers.js'
import FieldError from '../../components/FieldError.jsx'
import Message from '../../components/Message.jsx'

// A new customer's empty form
const EMPTY_CUSTOMER = {
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  shippingAddress: '',
  city: '',
  country: '',
}

// /customers/new and /customers/:id/edit: the form to register a customer or change one
function CustomerForm() {
  // There is no id on /customers/new
  const { id } = useParams()
  const navigate = useNavigate()
  const [customer, setCustomer] = useState(id ? null : EMPTY_CUSTOMER)
  const [error, setError] = useState('')
  // The server's message for each field, such as { email: "Email is not a valid address." }
  const [fieldErrors, setFieldErrors] = useState({})
  const [saving, setSaving] = useState(false)

  // When editing, loads the customer to fill in the form
  useEffect(() => {
    if (id) {
      getCustomer(id)
        .then((data) => {
          // A text box can't hold null, so a customer without a country gets ''
          setCustomer({ ...data, country: data.country ?? '' })
        })
        .catch((err) => setError(err.message))
    }
  }, [id])

  // Copies what was typed into the customer. Each input's name is the field it changes.
  function handleChange(event) {
    const { name, value } = event.target
    setCustomer((current) => ({ ...current, [name]: value }))
  }

  // Sends the customer to api-gateway, then opens the customer's page with a green message
  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    try {
      const saved = id ? await updateCustomer(id, customer) : await createCustomer(customer)
      navigate(`/customers/${saved.customerId}`, { state: { message: `Customer ${saved.customerId} saved.` } })
    } catch (err) {
      setError(err.message)
      setFieldErrors(err.errors ?? {})
      setSaving(false)
    }
  }

  const title = id ? `Edit customer ${id}` : 'Register a customer'
  const backPath = id ? `/customers/${id}` : '/customers'

  // When editing, "Loading..." or the error until the customer arrives
  if (customer === null) {
    return (
      <main className="page">
        <div className="card narrow">
          <h1>{title}</h1>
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
        <h1>{title}</h1>
        <Message type="error" text={error} />

        {/* noValidate leaves every check to the server, so the messages are the same as the REST API's */}
        <form className="form" onSubmit={handleSubmit} noValidate>
          <div className="row">
            <div className="field">
              <label htmlFor="firstName">First name <span className="required">*</span></label>
              <input type="text" id="firstName" name="firstName" value={customer.firstName}
                onChange={handleChange} placeholder="ex: Emma" />
              <FieldError text={fieldErrors.firstName} />
            </div>
            <div className="field">
              <label htmlFor="lastName">Last name <span className="required">*</span></label>
              <input type="text" id="lastName" name="lastName" value={customer.lastName}
                onChange={handleChange} placeholder="ex: Brown" />
              <FieldError text={fieldErrors.lastName} />
            </div>
          </div>
          <div className="row">
            <div className="field">
              <label htmlFor="email">Email <span className="required">*</span></label>
              <input type="email" id="email" name="email" value={customer.email}
                onChange={handleChange} placeholder="ex: customer@example.com" />
              <FieldError text={fieldErrors.email} />
            </div>
            <div className="field">
              <label htmlFor="phone">Phone <span className="required">*</span></label>
              <input type="text" id="phone" name="phone" value={customer.phone}
                onChange={handleChange} placeholder="ex: 416-555-0201" />
              <span className="hint">7 to 20 characters: digits, spaces, +, -, ( and )</span>
              <FieldError text={fieldErrors.phone} />
            </div>
          </div>
          <div className="field">
            <label htmlFor="shippingAddress">Shipping address <span className="required">*</span></label>
            <input type="text" id="shippingAddress" name="shippingAddress" value={customer.shippingAddress}
              onChange={handleChange} placeholder="ex: 100 Main St" />
            <FieldError text={fieldErrors.shippingAddress} />
          </div>
          <div className="row">
            <div className="field">
              <label htmlFor="city">City <span className="required">*</span></label>
              <input type="text" id="city" name="city" value={customer.city}
                onChange={handleChange} placeholder="ex: Toronto" />
              <FieldError text={fieldErrors.city} />
            </div>
            <div className="field">
              <label htmlFor="country">Country</label>
              <input type="text" id="country" name="country" value={customer.country}
                onChange={handleChange} placeholder="ex: Canada" />
              <span className="hint">Optional</span>
            </div>
          </div>

          <div className="buttons">
            <button type="submit" className="btn" disabled={saving}>Save customer</button>
            <Link className="btn btn-secondary" to={backPath}>Back</Link>
          </div>
        </form>
      </div>
    </main>
  )
}

export default CustomerForm
