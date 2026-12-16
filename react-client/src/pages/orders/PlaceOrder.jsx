/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getCustomers } from '../../api/customers.js'
import { placeOrder } from '../../api/orders.js'
import { getProducts } from '../../api/products.js'
import FieldError from '../../components/FieldError.jsx'
import Message from '../../components/Message.jsx'
import { formatMoney, toNumber } from '../../format.js'

// Builds a new order from one customer and one or more available products.
function PlaceOrder() {
  const navigate = useNavigate()
  const [customers, setCustomers] = useState([]); const [products, setProducts] = useState([])
  const [customerId, setCustomerId] = useState(''); const [shippingAddress, setShippingAddress] = useState('')
  const [items, setItems] = useState([{ productId: '', quantity: '1' }]); const [error, setError] = useState(''); const [fieldErrors, setFieldErrors] = useState({}); const [saving, setSaving] = useState(false)
  useEffect(() => { getCustomers().then(setCustomers).catch((err) => setError(err.message)); getProducts().then(setProducts).catch((err) => setError(err.message)) }, [])
  const available = products.filter((p) => p.status === 'AVAILABLE')
  const total = items.reduce((sum, row) => { const product = available.find((p) => String(p.productId) === row.productId); return sum + (product ? Number(product.price) * (Number(row.quantity) || 0) : 0) }, 0)
  function changeItem(index, key, value) { setItems((rows) => rows.map((row, i) => i === index ? { ...row, [key]: value } : row)) }
  function changeCustomer(value) { setCustomerId(value); const customer = customers.find((c) => String(c.customerId) === value); setShippingAddress(customer ? `${customer.shippingAddress}, ${customer.city}` : '') }
  async function submit(event) {
    event.preventDefault(); setSaving(true); setError(''); setFieldErrors({})
    const body = { customerId: toNumber(customerId), shippingAddress, items: items.map((row) => ({ productId: toNumber(row.productId), quantity: toNumber(row.quantity) })) }
    try { const saved = await placeOrder(body); navigate(`/orders/${saved.orderId}`, { state: { message: `Order ${saved.orderId} placed successfully.` } }) }
    catch (err) { setError(err.message); setFieldErrors(err.errors ?? {}); setSaving(false) }
  }
  return <main className="page"><div className="card narrow"><h1>Place an order</h1><Message type="error" text={error} />
    <form className="form" onSubmit={submit} noValidate><div className="field"><label htmlFor="customerId">Customer <span className="required">*</span></label><select id="customerId" value={customerId} onChange={(e) => changeCustomer(e.target.value)}><option value="">Choose a customer</option>{customers.map((c) => <option key={c.customerId} value={c.customerId}>{c.firstName} {c.lastName}</option>)}</select><FieldError text={fieldErrors.customerId} /></div>
      <div className="field"><label htmlFor="shippingAddress">Shipping address</label><textarea id="shippingAddress" rows="2" value={shippingAddress} onChange={(e) => setShippingAddress(e.target.value)} /><span className="hint">Prefilled from the customer's profile. Change it for this order if needed.</span><FieldError text={fieldErrors.shippingAddress} /></div>
      <h2>Products</h2>{items.map((row, index) => { const chosen = available.find((p) => String(p.productId) === row.productId); const options = available.filter((p) => !items.some((other, i) => i !== index && other.productId === String(p.productId)) || String(p.productId) === row.productId); return <div className="row" key={index}>
        <div className="field"><label htmlFor={`product-${index}`}>Product</label><select id={`product-${index}`} value={row.productId} onChange={(e) => changeItem(index, 'productId', e.target.value)}><option value="">Choose a product</option>{options.map((p) => <option key={p.productId} value={p.productId}>{p.productName} ({p.quantityAvailable} available, {formatMoney(p.price)})</option>)}</select>{index > 0 && <button type="button" className="btn btn-small btn-secondary" onClick={() => setItems((rows) => rows.filter((_, i) => i !== index))}>Remove</button>}</div>
        <div className="field"><label htmlFor={`quantity-${index}`}>Quantity</label><input id={`quantity-${index}`} type="number" min="1" max={chosen?.quantityAvailable ?? ''} value={row.quantity} onChange={(e) => changeItem(index, 'quantity', e.target.value)} /><span className="hint">{chosen ? `Up to ${chosen.quantityAvailable} available` : 'Choose a product first'}</span><FieldError text={fieldErrors.items} /></div>
      </div>})}<button type="button" className="btn btn-secondary" onClick={() => setItems((rows) => [...rows, { productId: '', quantity: '1' }])}>Add product</button>
      <p><strong>Estimated total: {formatMoney(total)}</strong></p><span className="hint">The service calculates and saves the official total when the order is placed.</span>
      <div className="buttons"><button className="btn" disabled={saving}>Place order</button><Link className="btn btn-secondary" to="/orders">Cancel</Link></div>
    </form></div></main>
}
export default PlaceOrder
