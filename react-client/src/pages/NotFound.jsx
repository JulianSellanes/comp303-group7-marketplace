/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { Link } from 'react-router-dom'

// Shown for any URL that isn't one of the app's pages
function NotFound() {
  return (
    <main className="page">
      <div className="card narrow">
        <h1>Page not found</h1>
        <p className="note">There is no page at this address.</p>
        <div className="buttons">
          <Link className="btn" to="/">Go to the Dashboard</Link>
        </div>
      </div>
    </main>
  )
}

export default NotFound
