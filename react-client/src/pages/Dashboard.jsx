/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getDashboard } from '../api/dashboard.js'
import Message from '../components/Message.jsx'
import StatusBadge from '../components/StatusBadge.jsx'

// The four count cards: the summary's field, the card's label and the page it opens
const COUNT_CARDS = [
  { field: 'sellers', label: 'Sellers', path: '/sellers' },
  { field: 'products', label: 'Products', path: '/products' },
  { field: 'customers', label: 'Customers', path: '/customers' },
  { field: 'orders', label: 'Orders', path: '/orders' },
]

// The order statuses, in the order an order goes through them
const STATUSES = ['PLACED', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED']

// The home page (/): the counts, a bar per order status and the products that are running out
function Dashboard() {
  const [summary, setSummary] = useState(null)
  const [error, setError] = useState('')

  // Loads the summary from api-gateway once, when the page opens
  useEffect(() => {
    getDashboard()
      .then((data) => setSummary(data))
      .catch((err) => setError(err.message))
  }, [])

  // The orders in each status. The status with the most orders gets the full-length bar.
  const counts = STATUSES.map((status) => summary?.ordersByStatus[status] ?? 0)
  const largest = Math.max(1, ...counts)

  return (
    <>
      <section className="hero">
        <h1>Group 7 Marketplace</h1>
        <p>Manage the sellers, the products they list, the customers and their orders.</p>
      </section>

      <main className="page">
        {summary === null ? (
          <div className="card narrow">
            <Message type="error" text={error} />
            {!error && <p className="loading">Loading...</p>}
          </div>
        ) : (
          <>
            <div className="cards">
              {COUNT_CARDS.map((card) => (
                <Link className="count-card" to={card.path} key={card.field}>
                  <span className="count">{summary[card.field]}</span>
                  <span className="count-label">{card.label}</span>
                </Link>
              ))}
            </div>

            <div className="panels">
              <div className="card">
                <h2>Orders per status</h2>
                {STATUSES.map((status, index) => (
                  <div className="bar-row" key={status}>
                    <StatusBadge status={status} />
                    <div className="bar-track">
                      <div className={`bar bar-${status}`} style={{ width: `${(counts[index] / largest) * 100}%` }}></div>
                    </div>
                    <span className="bar-count">{counts[index]}</span>
                  </div>
                ))}
              </div>

              <div className="card">
                <h2>Low stock (5 units or fewer)</h2>
                {summary.lowStockProducts.length === 0 ? (
                  <p className="note">No product is low on stock.</p>
                ) : (
                  <div className="table-wrap">
                    <table>
                      <thead>
                        <tr>
                          <th>Product</th>
                          <th className="number">Units left</th>
                          <th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {summary.lowStockProducts.map((product) => (
                          <tr key={product.productId}>
                            <td><Link to={`/products/${product.productId}`}>{product.productName}</Link></td>
                            <td className="number">{product.quantityAvailable}</td>
                            <td><StatusBadge status={product.status} /></td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          </>
        )}
      </main>
    </>
  )
}

export default Dashboard
