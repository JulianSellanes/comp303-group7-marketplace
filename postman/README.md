# Postman: testing marketplace-service

[marketplace-service.postman_collection.json](marketplace-service.postman_collection.json) has every request of the marketplace-service REST API. Each request also has tests that check its answer, so one click runs and checks all of them. These steps assume you have never used Postman.

The collection has five folders, which run in this order:

| Folder | What it does |
| --- | --- |
| Sellers | Reads the sample sellers, then creates two sellers for this run: one ACTIVE and one INACTIVE. |
| Products | Reads and searches the sample products, creates a product with 2 units, and checks the stock rule. |
| Customers | Reads the sample customers and creates a customer for this run. |
| Orders | Places an order and cancels it, then walks a second order through every status. |
| Cleanup | Deletes everything the run created. |

Every folder also tries the requests the rules refuse, such as 400, 404 and 409.

## 1. Start the services

1. In Eclipse, start **eureka-server** with **Run As → Spring Boot App**.
2. Start **marketplace-service** the same way. It needs `MONGODB_URI` in its run configuration (see the root [README](../README.md)).
3. Wait until the marketplace-service console shows `Started MarketplaceServiceApplication`.

## 2. Import the collection

1. Open the Postman desktop app.
2. Click **Import**, at the top of the left sidebar.
3. Drag `postman/marketplace-service.postman_collection.json` from your copy of the repo into the window, or click **files** and pick it.
4. A collection called **marketplace-service** appears in the left sidebar, under **Collections**.

If you imported an older copy before, delete it first (right-click it → **Delete**), so you don't end up with two.

## 3. Run every request at once

1. In the left sidebar, hover over **marketplace-service** and click the **⋯** button next to it. Choose **Run collection** (just **Run** in some versions).
2. The Runner opens with every request ticked, in order. Keep that order, because later requests use the IDs that earlier ones save.
3. Click the orange **Run marketplace-service** button.
4. Every test should pass and show in green. The tabs at the top count the passed and failed tests.

The run creates its own sellers, product, customer and orders, and the Cleanup folder deletes them at the end. The sample data stays as it was.

## 4. Send one request by hand

1. In the left sidebar, open **marketplace-service**, then a folder, then click a request. It opens in a tab.
2. Click **Send**. The answer appears at the bottom:
   - the status code, such as `201 Created`, on the right
   - the JSON under **Body**
   - the checks under **Test Results**
3. Each request has a description that says what to expect. Postman shows it in the documentation panel on the right side of the request.

`{{ms1}}` in the URLs is the address of marketplace-service, `http://localhost:8081`. Values such as `{{sellerId}}` are filled in by the requests that create those records. Running the whole collection once fills them all in. To see the values, click the collection and open its **Variables** tab.

## If something fails

- **Every request fails with "Could not send request" or ECONNREFUSED.** marketplace-service isn't running, or not on port 8081.
- **Tests that read sample data fail**, such as "Seller 1 is Maple Tech". Someone changed or deleted the sample data. These tests expect seller 1, product 1, product 9, customer 1 and order 1 as `DataSeeder` saved them.
- **The run stopped halfway.** The records it created stay in the database. You can delete them in Compass: the sellers Harbour Crafts and Old Town Antiques, the product Handmade Mug, the customer Mia Roberts, and Mia's orders.

## After you change the collection

1. Import the latest file from the repo first, so you don't overwrite someone else's changes.
2. Change the collection in Postman.
3. Click **⋯** next to the collection → **Export**. Keep **Collection v2.1**, click **Export**, and save the file over `postman/marketplace-service.postman_collection.json`.
4. Commit the file.
