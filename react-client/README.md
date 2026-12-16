# react-client

Project 4 of the Group 7 Online Marketplace: the React app, built with Vite and React 19. It runs on http://localhost:5173 and calls only api-gateway, at `http://localhost:8082/api`. api-gateway passes each call on to marketplace-service.

## Start it

1. Start eureka-server, marketplace-service and api-gateway (see the root README).
2. In this folder, run `npm install` once after cloning, and again when `package.json` changes.
3. Run `npm run dev` and open http://localhost:5173.

Open it as `localhost`, not `127.0.0.1`, since api-gateway only accepts calls from `http://localhost:5173`. When port 5173 is busy, Vite stops with an error instead of moving to another port.

## Pages

| URL | Page |
| --- | --- |
| `/` | Dashboard: the counts, a bar per order status and the products with 5 units or fewer |
| `/sellers` | A table of sellers, with View, Edit and Delete |
| `/sellers/:id` | One seller and their products |
| `/sellers/new` and `/sellers/:id/edit` | Add or edit a seller |
| `/products` | Product cards, with a name and category search and an "Available only" box |
| `/products/:id` | One product, its seller, and a form for its stock and status |
| `/products/new` and `/products/:id/edit` | Add or edit a product |
| `/customers` | A table of customers, with View, Edit and Delete |
| `/customers/:id` | One customer, their orders, and a link to place an order for them |
| `/customers/new` and `/customers/:id/edit` | Register or edit a customer |
| `/orders` | A table of orders, newest first, with a customer drop-down |
| `/orders/new` | Place an order: a customer, product rows, and a total that updates as you type |
| `/orders/:id` | One order, its items, and the buttons its status allows |

Any other URL shows a "Page not found" page.

## Folders

- `src/api/`: `client.js`, with api-gateway's address and the `request()` helper, plus one file per entity
- `src/components/`: the pieces several pages use: the top bar, the message boxes, the status labels and the field messages
- `src/pages/`: the Dashboard, the Not found page, and one folder per entity
- `src/format.js`: shows prices as $34.50 and dates as 2026-12-08 14:30

## npm scripts

| Script | What it does |
| --- | --- |
| `npm run dev` | Starts the app on http://localhost:5173 and reloads the page on every change |
| `npm run lint` | Checks the code with ESLint |
| `npm run build` | Builds the app into `dist/`, which git ignores |
| `npm run preview` | Serves `dist/` on port 4173. api-gateway only accepts calls from port 5173, so the pages can't load data there. |
