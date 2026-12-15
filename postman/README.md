# Postman: testing marketplace-service

[marketplace-service.postman_collection.json](marketplace-service.postman_collection.json) has every request of the marketplace-service REST API. Each request also has tests that check its answer, so one click runs and checks all of them. These steps assume you have never used Postman.

The collection has six folders, which run in this order:

| Folder | What it does |
| --- | --- |
| Security | Checks who may call the API: no credentials and a wrong password give 401, `user` gives 403, and `gateway` and `admin` give 200. |
| Sellers | Reads the sample sellers, then creates two sellers for this run: one ACTIVE and one INACTIVE. |
| Products | Reads and searches the sample products, creates a product with 2 units, and checks the stock rule. |
| Customers | Reads the sample customers and creates a customer for this run. |
| Orders | Places an order and cancels it, then walks a second order through every status. |
| Cleanup | Deletes everything the run created. |

The other folders also try the requests the rules refuse, such as 400, 404 and 409.

Every request signs in as `admin` with HTTP Basic, set once on the collection's **Authorization** tab. Only the Security folder signs in differently, on purpose.

## 1. Start the services

1. In Eclipse, start **eureka-server** with **Run As → Spring Boot App**.
2. Start **marketplace-service** the same way. It needs `MONGODB_URI` and the three passwords in its run configuration (see the root [README](../README.md)).
3. Wait until the marketplace-service console shows `Started MarketplaceServiceApplication`.

## 2. Import the collection

1. Open the Postman desktop app.
2. Click **Import**, at the top of the left sidebar.
3. Drag `postman/marketplace-service.postman_collection.json` from your copy of the repo into the window, or click **files** and pick it.
4. A collection called **marketplace-service** appears in the left sidebar, under **Collections**.

If you imported an older copy before, delete it first (right-click it → **Delete**), so you don't end up with two.

## 3. Type in the passwords

The passwords stay on your PC and never go into the repo. They're the same ones as in marketplace-service's run configuration, and Julian shares them in the group chat.

1. In the left sidebar, click **marketplace-service** itself, not a folder or a request. Its settings open in a tab.
2. Open the **Variables** tab. `adminPassword`, `userPassword` and `gatewayPassword` are near the top, with no value.
3. Type each password into the **Current value** column. Leave **Initial value** empty, because that's the value Postman exports.
4. Press **Ctrl+S** to save.

After importing a new copy of the collection, type them in again.

## 4. Run every request at once

1. In the left sidebar, hover over **marketplace-service** and click the **⋯** button next to it. Choose **Run collection** (just **Run** in some versions).
2. The Runner opens with every request ticked, in order. Keep that order, because later requests use the IDs that earlier ones save.
3. Click the orange **Run marketplace-service** button.
4. Every test should pass and show in green. The tabs at the top count the passed and failed tests.

The run creates its own sellers, product, customer and orders, and the Cleanup folder deletes them at the end. The sample data stays as it was.

## 5. Send one request by hand

1. In the left sidebar, open **marketplace-service**, then a folder, then click a request. It opens in a tab.
2. Click **Send**. The answer appears at the bottom:
   - the status code, such as `201 Created`, on the right
   - the JSON under **Body**
   - the checks under **Test Results**
3. Each request has a description that says what to expect. Postman shows it in the documentation panel on the right side of the request.

`{{ms1}}` in the URLs is the address of marketplace-service, `http://localhost:8081`. Values such as `{{sellerId}}` are filled in by the requests that create those records. Running the whole collection once fills them all in. To see the values, click the collection and open its **Variables** tab.

## If something fails

- **Every request fails with "Could not send request" or ECONNREFUSED.** marketplace-service isn't running, or not on port 8081.
- **Requests answer 401 instead of their usual code.** The password they sign in with is empty or wrong: `adminPassword` for most requests, and `userPassword` or `gatewayPassword` in the Security folder. Each must match `ADMIN_PASSWORD`, `USER_PASSWORD` or `GATEWAY_PASSWORD` in marketplace-service's run configuration.
- **Tests that read sample data fail**, such as "Seller 1 is Maple Tech". Someone changed or deleted the sample data. These tests expect seller 1, product 1, product 9, customer 1 and order 1 as `DataSeeder` saved them.
- **The run stopped halfway.** The records it created stay in the database. You can delete them in Compass: the sellers Harbour Crafts and Old Town Antiques, the product Handmade Mug, the customer Mia Roberts, and Mia's orders.

## After you change the collection

1. Import the latest file from the repo first, so you don't overwrite someone else's changes.
2. Change the collection in Postman.
3. Click **⋯** next to the collection → **Export**. Keep **Collection v2.1**, click **Export**, and save the file over `postman/marketplace-service.postman_collection.json`.
4. Open the exported file in a text editor and search it for your passwords. They must not be in it. If one is, empty that variable's **Initial value**, save and export again.
5. Commit the file.

# Postman: testing api-gateway

[api-gateway.postman_collection.json](api-gateway.postman_collection.json) tests api-gateway on port 8082, the API React uses. It needs no passwords, because api-gateway signs in to marketplace-service by itself.

It runs the same Sellers, Products, Customers, Orders and Cleanup folders as the marketplace-service collection, with the same tests, but through the gateway. When they pass, the gateway has passed every answer and status code on unchanged. Two folders come first:

| Folder | What it does |
| --- | --- |
| Gateway | Calls the gateway without credentials (200), checks that the React dev server may call it from the browser (CORS) and that other sites may not (403), and sends two requests the gateway refuses itself (400 and 404). |
| Dashboard | Checks `GET /api/dashboard`, which only api-gateway has: the counts, the orders per status and the low-stock products. |

## Run it

1. Start **eureka-server**, **marketplace-service** and **api-gateway**, in that order. api-gateway needs `GATEWAY_PASSWORD` in its run configuration (see the root [README](../README.md)).
2. Open http://localhost:8761 and wait until both MARKETPLACE-SERVICE and API-GATEWAY are listed. That takes up to 30 seconds.
3. Import `postman/api-gateway.postman_collection.json`, the same way as in "2. Import the collection" above.
4. Run the whole collection, the same way as in "4. Run every request at once" above. There are no passwords to type in first.

`{{gateway}}` in the URLs is `http://localhost:8082`.

## If something fails

- **Every request answers 503** "marketplace-service is not available". marketplace-service isn't running, or hasn't registered with Eureka yet. Wait 30 seconds and run again.
- **Every request answers 502** "api-gateway could not sign in to marketplace-service". `GATEWAY_PASSWORD` in api-gateway's run configuration isn't the same as in marketplace-service's.
- **"Could not send request" or ECONNREFUSED.** api-gateway isn't running, or not on port 8082.

## Checks to do by hand

These change what's running, so they aren't in the collection:

1. Stop marketplace-service. Send any request: it answers 503 with the JSON message, and api-gateway keeps running. Start marketplace-service again, and once it's back on the Eureka dashboard, requests work again.
2. Change `GATEWAY_PASSWORD` in api-gateway's run configuration to a wrong value and restart api-gateway. Requests answer 502. Change it back afterwards.
