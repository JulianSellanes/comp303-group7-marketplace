/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { getCustomers } from '../../api/customers.js'
import { placeOrder } from '../../api/orders.js'
import { getProducts } from '../../api/products.js'
import FieldError from '../../components/FieldError.jsx'
import Message from '../../components/Message.jsx'
import { formatMoney, toNumber } from '../../format.js'

// A new product row: no product picked yet, and 1 unit
const EMPTY_ROW = { productId: '', quantity: '1' }

// The address marketplace-service uses when the box is left empty, such as "100 Main St, Toronto"
function addressOf(customer) {
  return `${customer.shippingAddress}, ${customer.city}`
}

// /orders/new: pick a customer, add product rows and place the order.
// /orders/new?customerId=4 opens with that customer picked, for the link on a customer's page.
function PlaceOrder() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  // The customer from the link, or '' when Place Order was opened from the top bar
  const linkedCustomerId = searchParams.get('customerId') ?? ''
  const [customers, setCustomers] = useState([])
  const [products, setProducts] = useState([])
  const [customerId, setCustomerId] = useState(linkedCustomerId)
  const [shippingAddress, setShippingAddress] = useState('')
  // One entry per product row, holding what its drop-down and number box show
  const [rows, setRows] = useState([EMPTY_ROW])
  const [error, setError] = useState('')
  // The server's message for each field. A row's fields have names like items[0].quantity.
  const [fieldErrors, setFieldErrors] = useState({})
  const [saving, setSaving] = useState(false)

  // Loads the customers and the products for the drop-downs.
  // When the link picked a customer, their address is filled in once the customers arrive.
  useEffect(() => {
    getCustomers()
      .then((data) => {
        setCustomers(data)
        const linked = data.find((customer) => String(customer.customerId) === linkedCustomerId)
        if (linked) {
          setShippingAddress(addressOf(linked))
        }
      })
      .catch((err) => setError(err.message))
    getProducts()
      .then((data) => setProducts(data))
      .catch((err) => setError(err.message))
  }, [linkedCustomerId])

  // Only AVAILABLE products can be ordered
  const available = products.filter((product) => product.status === 'AVAILABLE')

  // The product picked in a row, or undefined while none is
  function productOf(row) {
    return available.find((product) => String(product.productId) === row.productId)
  }

  // A row's drop-down: the available products that no other row has picked
  function optionsFor(index) {
    const pickedElsewhere = rows.filter((_, i) => i !== index).map((row) => row.productId)
    return available.filter((product) => !pickedElsewhere.includes(String(product.productId)))
  }

  // A row's price × quantity, or 0 until it has both
  function subtotalOf(row) {
    const product = productOf(row)
    return product ? product.price * (Number(row.quantity) || 0) : 0
  }

  // The total under the rows. The total that gets saved still comes from marketplace-service.
  const total = rows.reduce((sum, row) => sum + subtotalOf(row), 0)

  // Picks a customer and fills in their address, which can still be changed
  function handleCustomerChange(event) {
    const picked = event.target.value
    setCustomerId(picked)
    const customer = customers.find((c) => String(c.customerId) === picked)
    setShippingAddress(customer ? addressOf(customer) : '')
  }

  // Changes the product or the quantity of one row
  function handleRowChange(index, field, value) {
    setRows((current) => current.map((row, i) => (i === index ? { ...row, [field]: value } : row)))
  }

  // Adds an empty row under the others
  function handleAddRow() {
    setRows((current) => [...current, EMPTY_ROW])
  }

  // Takes a row out. The field messages go too, since they point at rows by their position.
  function handleRemoveRow(index) {
    setRows((current) => current.filter((_, i) => i !== index))
    setFieldErrors({})
  }

  // Sends the order to api-gateway, then opens its page with a green message.
  // Empty rows are sent too, so the row numbers in the server's messages match the rows on screen.
  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    const order = {
      customerId: toNumber(customerId),
      shippingAddress,
      items: rows.map((row) => ({ productId: toNumber(row.productId), quantity: toNumber(row.quantity) })),
    }
    try {
      const saved = await placeOrder(order)
      navigate(`/orders/${saved.orderId}`, { state: { message: `Order ${saved.orderId} placed.` } })
    } catch (err) {
      // Such as "Not enough stock of Wireless Mouse: 500 ordered, 40 left." The rows stay as they are.
      setError(err.message)
      setFieldErrors(err.errors ?? {})
      setSaving(false)
    }
  }

  // Back to the customer's page when the link opened this page, or else to Orders
  const backPath = linkedCustomerId ? `/customers/${linkedCustomerId}` : '/orders'

  return (
    <main className="page">
      <div className="card narrow">
        <h1>Place an order</h1>
        <Message type="error" text={error} />

        {/* noValidate leaves every check to the server, so the messages are the same as the REST API's */}
        <form className="form" onSubmit={handleSubmit} noValidate>
          <div className="field half">
            <label htmlFor="customerId">Customer <span className="required">*</span></label>
            <select id="customerId" value={customerId} onChange={handleCustomerChange}>
              <option value="">Choose a customer</option>
              {customers.map((customer) => (
                <option key={customer.customerId} value={customer.customerId}>
                  {customer.firstName} {customer.lastName}
                </option>
              ))}
            </select>
            <FieldError text={fieldErrors.customerId} />
          </div>
          <div className="field">
            <label htmlFor="shippingAddress">Shipping address</label>
            <input type="text" id="shippingAddress" value={shippingAddress}
              onChange={(event) => setShippingAddress(event.target.value)} placeholder="ex: 100 Main St, Toronto" />
            <span className="hint">Filled in from the customer. You can change it for this order.</span>
          </div>

          <h2>Products</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Product</th>
                  <th className="quantity-column">Quantity</th>
                  <th className="number">Subtotal</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row, index) => (
                  <tr key={index}>
                    <td>
                      <select value={row.productId} aria-label={`Product ${index + 1}`}
                        onChange={(event) => handleRowChange(index, 'productId', event.target.value)}>
                        <option value="">Choose a product</option>
                        {optionsFor(index).map((product) => (
                          <option key={product.productId} value={product.productId}>
                            {product.productName} ({formatMoney(product.price)}, {product.quantityAvailable} left)
                          </option>
                        ))}
                      </select>
                      <FieldError text={fieldErrors[`items[${index}].productId`]} />
                    </td>
                    <td>
                      {/* The arrows stop at the units left. A bigger typed number gets the server's 409. */}
                      <input type="number" min="1" step="1" max={productOf(row)?.quantityAvailable}
                        value={row.quantity} aria-label={`Quantity ${index + 1}`}
                        onChange={(event) => handleRowChange(index, 'quantity', event.target.value)} />
                      <FieldError text={fieldErrors[`items[${index}].quantity`]} />
                    </td>
                    <td className="number">{formatMoney(subtotalOf(row))}</td>
                    <td className="actions">
                      <button type="button" className="btn btn-small btn-secondary" onClick={() => handleRemoveRow(index)}>
                        Remove
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
              <tfoot>
                <tr>
                  <td colSpan="2"><strong>Total</strong></td>
                  <td className="number"><strong>{formatMoney(total)}</strong></td>
                  <td></td>
                </tr>
              </tfoot>
            </table>
          </div>
          {/* Such as "An order needs at least one item." */}
          <FieldError text={fieldErrors.items} />

          <div className="buttons">
            <button type="button" className="btn btn-secondary" onClick={handleAddRow}>Add product</button>
          </div>
          <div className="buttons">
            <button type="submit" className="btn" disabled={saving}>Place order</button>
            <Link className="btn btn-secondary" to={backPath}>Back</Link>
          </div>
        </form>
      </div>
    </main>
  )
}

export default PlaceOrder
