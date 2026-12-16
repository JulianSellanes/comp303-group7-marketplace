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

const EMPTY = { firstName: '', lastName: '', email: '', phone: '', shippingAddress: '', city: '', country: '' }
// Registers a customer or edits an existing profile.
function CustomerForm() {
  const { id } = useParams(); const navigate = useNavigate()
  const [customer, setCustomer] = useState(id ? null : EMPTY)
  const [error, setError] = useState(''); const [fieldErrors, setFieldErrors] = useState({}); const [saving, setSaving] = useState(false)
  useEffect(() => { if (id) getCustomer(id).then((data) => setCustomer({ ...data, country: data.country ?? '' })).catch((err) => setError(err.message)) }, [id])
  function handleChange(event) { setCustomer((value) => ({ ...value, [event.target.name]: event.target.value })) }
  async function handleSubmit(event) {
    event.preventDefault(); setSaving(true)
    try { const saved = id ? await updateCustomer(id, customer) : await createCustomer(customer); navigate(`/customers/${saved.customerId}`, { state: { message: `Customer ${saved.customerId} saved.` } }) }
    catch (err) { setError(err.message); setFieldErrors(err.errors ?? {}); setSaving(false) }
  }
  const fields = [['firstName', 'First name'], ['lastName', 'Last name'], ['email', 'Email'], ['phone', 'Phone'], ['shippingAddress', 'Shipping address'], ['city', 'City'], ['country', 'Country']]
  if (!customer) return <main className="page"><div className="card narrow"><h1>Edit customer {id}</h1><Message type="error" text={error} />{!error && <p className="loading">Loading...</p>}</div></main>
  return <main className="page"><div className="card narrow"><h1>{id ? `Edit customer ${id}` : 'Register a customer'}</h1><Message type="error" text={error} />
    <form className="form" onSubmit={handleSubmit} noValidate>{fields.map(([name, label]) => <div className="field" key={name}><label htmlFor={name}>{label}{name !== 'country' && <> <span className="required">*</span></>}</label><input id={name} name={name} value={customer[name] ?? ''} onChange={handleChange} /><FieldError text={fieldErrors[name]} /></div>)}
      <div className="buttons"><button className="btn" disabled={saving}>Save customer</button><Link className="btn btn-secondary" to={id ? `/customers/${id}` : '/customers'}>Back</Link></div>
    </form></div></main>
}
export default CustomerForm
