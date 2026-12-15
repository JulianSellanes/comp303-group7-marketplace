# Postman collection

## Import and run

1. Start Eureka, then start `marketplace-service` and wait for its MongoDB connection to succeed.
2. In Postman, select **Import**, choose **Files**, and select `marketplace-service.postman_collection.json`.
3. Expand the imported **marketplace-service** collection. Its collection authorization is already set to HTTP Basic with the demo `admin` account.
4. Confirm the collection variable `ms1` is `http://localhost:8081`. Change it only if the service uses a different local URL.
5. Select the collection's **Run** action and run all folders in order. Sellers, Products and Customers create and update demo records; the final Cleanup folder deletes those records. Orders exercises status progression, cancellation, stock restoration, and expected 400, 404 and 409 responses.
6. Review the test results. Each request inherits the collection response check, while requests for expected errors have an additional status assertion.

## Edit and export

Import the latest committed collection before editing it. After changes, open the collection menu, choose **Export**, select **Collection v2.1**, and save over `postman/marketplace-service.postman_collection.json`. Commit the updated file and this README together.

The collection uses seeded IDs for read-only and negative examples. It does not delete those seeded records. Use the shared database only when the team has agreed to run the collection; its order workflows temporarily change product stock and then restore it except for the delivered order.
