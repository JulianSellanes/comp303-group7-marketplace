/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { useEffect } from 'react'
import { BrowserRouter, Route, Routes, useLocation } from 'react-router-dom'
import NavBar from './components/NavBar.jsx'
import CustomerDetails from './pages/customers/CustomerDetails.jsx'
import CustomerForm from './pages/customers/CustomerForm.jsx'
import CustomerList from './pages/customers/CustomerList.jsx'
import Dashboard from './pages/Dashboard.jsx'
import NotFound from './pages/NotFound.jsx'
import OrderDetails from './pages/orders/OrderDetails.jsx'
import OrderList from './pages/orders/OrderList.jsx'
import PlaceOrder from './pages/orders/PlaceOrder.jsx'
import ProductDetails from './pages/products/ProductDetails.jsx'
import ProductForm from './pages/products/ProductForm.jsx'
import ProductList from './pages/products/ProductList.jsx'
import SellerDetails from './pages/sellers/SellerDetails.jsx'
import SellerForm from './pages/sellers/SellerForm.jsx'
import SellerList from './pages/sellers/SellerList.jsx'
import './App.css'

// The page that matches the URL. Every visit opens a fresh page at the top, as on a normal website.
function Pages() {
  const location = useLocation()

  // Scrolls back to the top whenever another page opens
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [location.key])

  // Each visit has its own key, so React builds the page anew and a form never keeps the last page's values
  return (
    <Routes key={location.key}>
      <Route path="/" element={<Dashboard />} />

      <Route path="/sellers" element={<SellerList />} />
      <Route path="/sellers/new" element={<SellerForm />} />
      <Route path="/sellers/:id" element={<SellerDetails />} />
      <Route path="/sellers/:id/edit" element={<SellerForm />} />

      <Route path="/products" element={<ProductList />} />
      <Route path="/products/new" element={<ProductForm />} />
      <Route path="/products/:id" element={<ProductDetails />} />
      <Route path="/products/:id/edit" element={<ProductForm />} />

      <Route path="/customers" element={<CustomerList />} />
      <Route path="/customers/new" element={<CustomerForm />} />
      <Route path="/customers/:id" element={<CustomerDetails />} />
      <Route path="/customers/:id/edit" element={<CustomerForm />} />

      <Route path="/orders" element={<OrderList />} />
      <Route path="/orders/new" element={<PlaceOrder />} />
      <Route path="/orders/:id" element={<OrderDetails />} />

      <Route path="*" element={<NotFound />} />
    </Routes>
  )
}

// The whole app: the top bar, the current page and the footer
function App() {
  return (
    <BrowserRouter>
      <NavBar />
      <Pages />
      <footer className="site-footer">COMP303-402 Group 7, Online Marketplace</footer>
    </BrowserRouter>
  )
}

export default App
