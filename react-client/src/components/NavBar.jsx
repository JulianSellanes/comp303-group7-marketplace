/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { Link, NavLink, useLocation } from 'react-router-dom'

// The navy top bar: the site name and the six links, with the current page's link underlined
function NavBar() {
  const location = useLocation()

  // Place Order's URL, /orders/new, starts with /orders, so the Orders link stays plain there
  function ordersLinkClass({ isActive }) {
    return isActive && location.pathname !== '/orders/new' ? 'active' : ''
  }

  return (
    <header className="site-header">
      <Link className="brand" to="/">Group 7 Marketplace</Link>
      <nav className="nav-links">
        <NavLink to="/" end>Dashboard</NavLink>
        <NavLink to="/sellers">Sellers</NavLink>
        <NavLink to="/products">Products</NavLink>
        <NavLink to="/customers">Customers</NavLink>
        <NavLink to="/orders/new">Place Order</NavLink>
        <NavLink to="/orders" className={ordersLinkClass}>Orders</NavLink>
      </nav>
    </header>
  )
}

export default NavBar
