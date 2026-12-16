# database

The "MongoDB Database" deliverable: the four collections of the group's `marketplace` database, exported from MongoDB Compass as JSON. They were exported right after a reset, so they hold exactly the sample data that marketplace-service's `DataSeeder` saves.

| File | Collection | Documents |
| --- | --- | --- |
| `sellers.json` | `sellers` | 3 sellers. Prairie Books is INACTIVE. |
| `products.json` | `products` | 9 products in all six categories, each with an image URL. The headphones are OUT_OF_STOCK, and the Java book is DISCONTINUED. |
| `customers.json` | `customers` | 4 customers. Lucas Garcia has no orders and no country. |
| `orders.json` | `orders` | 5 orders, one in each status, each with its items inside it |

Each document's `_id` is the entity's ID, such as the `sellerId`, and Spring Data adds `_class`, the Java class it was saved from. Dates are UTC times in MongoDB's `$date` form. All names, emails and phone numbers are made up.

## Importing is optional

When all four collections are empty, marketplace-service saves this same sample data by itself at startup (`config/DataSeeder.java`). Pointing it at an empty database is enough.

## Importing them with Compass

To load the files into an empty database by hand:

1. In Compass, connect to the MongoDB server and create the database `marketplace`, with `sellers` as its first collection.
2. Open `sellers`, click **Add Data** → **Import JSON or CSV file**, choose `sellers.json` and click **Import**.
3. Create the collections `products`, `customers` and `orders` in the same database, and import their files the same way.
