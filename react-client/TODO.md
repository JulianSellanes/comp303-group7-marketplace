# react-client: TODO

Project 4: the React front end, built with Vite and React 19, on port 5173. It talks only to api-gateway at `http://localhost:8082/api`, never to marketplace-service. Field names, rules and error answers are in the [marketplace-service guide](../marketplace-service/TODO.md), and api-gateway passes them on unchanged.

Start it with `npm run dev` in this folder, after eureka-server, marketplace-service and api-gateway are running (see the root README).

Tick a box (`- [x]`) in the same commit as the work. The other guides: [eureka-server](../eureka-server/TODO.md), [marketplace-service](../marketplace-service/TODO.md), [api-gateway](../api-gateway/TODO.md).

## Already done

- [x] Vite project with React 19, written in JavaScript (`.jsx` files) and started from `src/main.jsx`
- [x] Runs on http://localhost:5173
- [x] React Router (`react-router-dom` 7.18.7) is in `package.json`. After pulling, run `npm install` in this folder to get it.

## Shared setup

- [x] Replace the Vite demo page (logos and counter) in `App.jsx` and `App.css`. `index.html` loads `/vite.svg` as the tab icon, so delete that file only together with that line. Change the `<title>` in `index.html` too.
- [x] In `vite.config.js`, add `server: { port: 5173, strictPort: true }`. Without it, Vite quietly moves to port 5174 when 5173 is busy, and api-gateway's CORS setting then blocks every call.
- [x] Folders under `src`:
  - `api/`: `client.js`, plus one file per entity
  - `components/`: pieces that several pages use
  - `pages/`: one folder per entity, plus `Dashboard.jsx` and `NotFound.jsx` (any unknown URL)
  - `format.js`: prices as $34.50 and dates as 2026-12-08 14:30
- [x] `api/client.js`:
  - `BASE_URL = "http://localhost:8082/api"`, the only place the address appears
  - A `request(path, options)` helper that sends and reads JSON, and returns `null` for a 204. For any status outside 200–299, it throws an `Error` that carries the server's `message` and its `errors` (one message per field).
  - When `fetch` itself fails because api-gateway isn't running, the helper throws "Cannot reach api-gateway on port 8082."
- [x] `App.jsx` has a `<BrowserRouter>` with every route from the entity sections below. To begin with, each route points at an empty page component. After that, the work only touches page files, so nobody has to edit `App.jsx` at the same time.
- [x] `components/NavBar.jsx`: links to Dashboard, Sellers, Products, Customers, Place Order and Orders
- [x] `components/Message.jsx`: a green success banner or a red error banner. Errors show the server's `message`, and the field messages in `errors` go next to their form fields (`components/FieldError.jsx`).
- [x] `components/StatusBadge.jsx`: a coloured label for seller, product and order statuses, for example "Out of stock" for `OUT_OF_STOCK`
- [x] `pages/Dashboard.jsx` at `/` uses `GET /dashboard`, which only api-gateway has (see the [api-gateway guide](../api-gateway/TODO.md#dashboard-only-in-the-gateway)). It shows:
  - the counts
  - orders per status
  - the low-stock products
  - links to each page
- [x] Styles in `index.css` and `App.css`: a simple layout, tables or cards for lists, and readable forms
- [x] Ask before every delete (`window.confirm`), and show a success message after each save or delete

## Sellers

These pages use `GET` and `POST /sellers`, and `GET`, `PUT` and `DELETE /sellers/{id}`. The fields and rules are in [Sellers](../marketplace-service/TODO.md#sellers).

| Route | Page |
| --- | --- |
| `/sellers` | `pages/sellers/SellerList.jsx`: table of sellers with View, Edit and Delete |
| `/sellers/new` | `pages/sellers/SellerForm.jsx`: add a seller |
| `/sellers/:id` | `pages/sellers/SellerDetails.jsx`: the seller and their products (`GET /products/seller/{id}`) |
| `/sellers/:id/edit` | `pages/sellers/SellerForm.jsx`, filled in: edit a seller |

- [x] `api/sellers.js`: `getSellers()`, `getSeller(id)`, `createSeller(seller)`, `updateSeller(id, seller)` and `deleteSeller(id)`
- [x] The three page components and their routes
- [x] `registrationDate` is set by marketplace-service. Show it on the details page, but leave it out of the form.
- [x] Deleting a seller who still has products shows the server's 409 message

## Products

These pages use `GET` and `POST /products`, `GET`, `PUT` and `DELETE /products/{id}`, `GET /products/seller/{sellerId}`, and `GET /products/search?name=&category=`. The fields and rules are in [Products](../marketplace-service/TODO.md#products).

| Route | Page |
| --- | --- |
| `/products` | `pages/products/ProductList.jsx`: products as cards or a table. It has a name search box and a category drop-down, both through `/products/search`, and an "Available only" checkbox. |
| `/products/new` | `pages/products/ProductForm.jsx`: add a product. The seller comes from a drop-down of ACTIVE sellers. |
| `/products/:id` | `pages/products/ProductDetails.jsx`: the product, its image if it has one, its seller, and a small form to change the quantity and status |
| `/products/:id/edit` | `pages/products/ProductForm.jsx`, filled in: edit a product. The drop-down also lists the product's current seller. |

- [x] `api/products.js`: `getProducts()`, `getProduct(id)`, `getProductsBySeller(sellerId)`, `searchProducts(name, category)`, `createProduct(product)`, `updateProduct(id, product)` and `deleteProduct(id)`
- [x] The three page components and their routes
- [x] The quantity and status form sends the whole product with `PUT /products/{id}`, then shows the product that comes back. marketplace-service may change the status itself: 0 units makes it OUT_OF_STOCK, and going back above 0 makes it AVAILABLE.
- [x] Category drop-downs offer the same list marketplace-service accepts: Electronics, Clothing, Books, Home, Sports, Toys

## Customers

These pages use `GET` and `POST /customers`, and `GET`, `PUT` and `DELETE /customers/{id}`. The fields and rules are in [Customers](../marketplace-service/TODO.md#customers).

| Route | Page |
| --- | --- |
| `/customers` | `pages/customers/CustomerList.jsx`: table of customers |
| `/customers/new` | `pages/customers/CustomerForm.jsx`: register a customer |
| `/customers/:id` | `pages/customers/CustomerDetails.jsx`: the profile and the customer's order history (`GET /orders/customer/{id}`) |
| `/customers/:id/edit` | `pages/customers/CustomerForm.jsx`, filled in: edit a profile |

- [x] `api/customers.js`: `getCustomers()`, `getCustomer(id)`, `createCustomer(customer)`, `updateCustomer(id, customer)` and `deleteCustomer(id)`
- [x] The three page components and their routes
- [x] Deleting a customer who has orders shows the server's 409 message

## Orders

These pages use `GET` and `POST /orders`, `GET`, `PUT` and `DELETE /orders/{id}`, `GET /orders/customer/{customerId}`, `PATCH /orders/{id}/status` and `PATCH /orders/{id}/cancel`. The fields, rules and an example are in [Orders](../marketplace-service/TODO.md#orders).

| Route | Page |
| --- | --- |
| `/orders` | `pages/orders/OrderList.jsx`: table of orders, newest first, with a customer filter |
| `/orders/new` | `pages/orders/PlaceOrder.jsx`: place an order |
| `/orders/:id` | `pages/orders/OrderDetails.jsx`: one order, with its status buttons |

- [x] `api/orders.js`: `getOrders()`, `getOrder(id)`, `getOrdersByCustomer(customerId)`, `placeOrder(order)`, `updateOrderAddress(id, shippingAddress)`, `updateOrderStatus(id, status)`, `cancelOrder(id)` and `deleteOrder(id)`
- [x] `PlaceOrder.jsx`:
  - Pick a customer. Their shipping address fills in and can be changed.
  - Add product rows. Each row has a product drop-down and a quantity from 1 to that product's `quantityAvailable`. The drop-down lists AVAILABLE products only, and each product can be picked once.
  - A running total updates as the user types: price × quantity for each row, and the sum. The total marketplace-service saves is the official one, shown on the next page.
  - "Place order" sends `POST /orders` and then opens `/orders/{id}` with a success message. A 409, such as not enough stock, shows the server's message and leaves the form as it was.
- [x] `OrderDetails.jsx`:
  - The customer, date, shipping address and status, plus an items table (product, unit price, quantity, subtotal) and the total
  - One button for the next status only (PLACED → PROCESSING → SHIPPED → DELIVERED), which sends `PATCH /orders/{id}/status`
  - A Cancel button while the order is PLACED or PROCESSING. After a confirm, it sends `PATCH /orders/{id}/cancel`.
  - Optional: edit the shipping address (`PUT /orders/{id}`), and delete a CANCELLED or DELIVERED order
- [x] `OrderList.jsx`, with the customer filter (`GET /orders/customer/{id}`)

## Testing

JUnit and Postman don't cover React, so check each page by hand with all three backends running:

- [ ] Every list, details page and form works for all four entities
- [ ] A field error, such as a bad email or a negative price, shows next to its field
- [ ] Each 409 shows the server's message. Try each of these:
  - delete a seller who has products
  - order more than the stock
  - skip a status
  - cancel a shipped order
- [ ] With api-gateway stopped, pages show "Cannot reach api-gateway on port 8082." instead of going blank
- [ ] With marketplace-service stopped, pages show the gateway's 503 message
- [ ] No errors in the browser console (F12)
- [x] `npm run lint` passes

## Before submission

- [ ] Header at the top of every file you wrote: `.jsx`, `.js` and `.css` files.
  ```js
  /*
   * COMP303-402 Group 7, Final Group Project: Online Marketplace
   * Julian Sellanes (301494667), Josefina Sellanes (301494647),
   * Alice Huynh (301341638), Adrian Myers (301214610)
   * Submission date: <date>
   */
  ```
  In `index.html`, write it as `<!-- ... -->` right after `<!doctype html>`.
- [ ] Each component and function has a comment saying what it does
- [ ] Leave `node_modules` and `dist` out of the submission. GitHub's Download ZIP already does, since both are in `.gitignore`.
