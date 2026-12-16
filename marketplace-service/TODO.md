# marketplace-service: TODO

Microservice 1 (Project 2), on port 8081. It owns all the marketplace data: sellers, products, customers and orders, stored in the shared MongoDB Atlas database `marketplace`. That data is reached in two ways, and both go through the same service classes:

- a reactive REST API under `/api/...`, which api-gateway calls with WebClient
- Thymeleaf pages at http://localhost:8081 for managing everything in the browser

Spring Security lives in this service.

**The field lists, rules and endpoints in the entity sections below are the shared contract.** [api-gateway](../api-gateway/TODO.md) and [react-client](../react-client/TODO.md) build against them. If you change one, update this file in the same commit and tell the group.

Tick a box (`- [x]`) in the same commit as the work. The other guides: [eureka-server](../eureka-server/TODO.md), [api-gateway](../api-gateway/TODO.md), [react-client](../react-client/TODO.md).

## Already done

- [x] Spring Boot 4.1.3 project with Reactive Web (WebFlux on Netty), Reactive MongoDB, Thymeleaf, Validation, Eureka Discovery Client and DevTools
- [x] Port 8081. It registers with Eureka as `marketplace-service`.
- [x] The MongoDB Atlas connection string is read from the `MONGODB_URI` environment variable (see the root README)

## Shared setup

Do these first: every entity uses them.

### Structure

- [x] Packages under `com.group7.marketplace`:
  - `model`: entities, enums and small request classes
  - `repository`: one `ReactiveMongoRepository` per entity
  - `service`: the business rules. This is the only layer that uses the repositories.
  - `controller`: REST controllers (`@RestController`) and `GlobalExceptionHandler`
  - `web`: Thymeleaf controllers (`@Controller`)
  - `config`: `SecurityConfig`, `SecurityModelAdvice` and `DataSeeder`
- [x] Entity classes have only the empty constructor, plus getters and setters (Eclipse: Source → Generate Getters and Setters; this project has no Lombok). Boot 4 uses Jackson 3, and an all-arguments constructor can make it ignore field defaults such as `status = SellerStatus.ACTIVE`. Jackson 3 also sorts JSON fields alphabetically, so add `@JsonPropertyOrder` to keep the order of the tables below.
- [x] IDs are `Integer`. On create, the service sets the ID to the highest saved ID plus one, or 1 for the first record. The highest one comes from a repository method such as `findFirstByOrderBySellerIdDesc()`. An ID sent in a POST body is ignored. For PUT, the ID in the URL counts.
- [x] Validation messages are full sentences, such as "Email is required.". When a field has both `@NotBlank` and `@Pattern`, start the regex with `^$|` so a blank value shows only the "required" message.
- [x] Services return `Mono` for one record and `Flux` for lists, with operators such as `map`, `flatMap`, `filter` and `switchIfEmpty`. Errors are `Mono.error(new ResponseStatusException(status, message))`. Never call `block()` and never return `null`.

### Errors and status codes

- [x] `controller/GlobalExceptionHandler` (`@RestControllerAdvice(annotations = RestController.class)`) turns every REST error into JSON. It handles two kinds of error.
  - `WebExchangeBindException` means a body failed validation. The answer is 400 with one message per field:
    ```json
    { "status": 400, "message": "Validation failed.", "errors": { "email": "Email is not a valid address." } }
    ```
  - `ResponseStatusException` comes from the services, and from Spring for broken JSON or an unknown enum value. The answer uses its own status:
    ```json
    { "status": 404, "message": "Seller 7 was not found." }
    ```
- [x] Every entity uses the same status codes:

| Code | When |
| --- | --- |
| 200 OK | GET, PUT and PATCH |
| 201 Created | POST, with the saved record in the body (`@ResponseStatus(HttpStatus.CREATED)`) |
| 204 No Content | DELETE (`@ResponseStatus(HttpStatus.NO_CONTENT)`) |
| 400 Bad Request | Validation failed, the JSON is broken, or the body names a record that doesn't exist, such as an unknown `sellerId` |
| 404 Not Found | The ID in the URL doesn't exist |
| 409 Conflict | The request is fine, but the current data doesn't allow it. Examples: not enough stock, a status change that isn't allowed, deleting a seller who still has products. |

### Pages

- [x] `templates/fragments.html` holds the `<head>`, the navigation menu and a footer. Every page includes them with `th:replace`, and all styles go in `static/css/style.css`.
- [x] The navigation menu has the items Instructions.md lists, plus the signed-in user's name and a Logout button:

| Menu item | Route |
| --- | --- |
| Home | `/` |
| Manage Sellers | `/sellers` |
| Manage Products | `/products` |
| View Products by Seller | `/products/by-seller` |
| Customer Profiles | `/customers` |
| Place Orders | `/orders/new` |
| Order History | `/orders` |

- [x] `web/HomeController`: `GET /` shows `index.html`. It's a small dashboard with the number of sellers, products, customers and orders, and links to each page.
- [x] Web controllers call the services, never the REST controllers or `/api` URLs.
  - When a service fails with a `ResponseStatusException`, the controller catches it with `onErrorResume` and shows its message on the page, for example by redirecting with `?error=...`.
  - Validation errors show next to their fields with `th:errors`.
- [x] `templates/error/error.html` is the error page for the browser. Boot's error handler shows it for any error a page doesn't handle itself (400, 403, 404 and 500), with the status and one sentence about it. The REST API keeps its JSON errors.
- [x] `messages.properties` swaps Spring's long "Failed to convert..." message for "Enter a whole number." or "Enter a number." when a number box gets letters

### Security

The Thymeleaf pages use a login form, and `/api/**` uses HTTP Basic. Do this early, because once it's on, Postman and api-gateway need a username and password.

| Account | Roles | Can do |
| --- | --- | --- |
| `user` | USER | Sign in, view every page, register customers, place and cancel orders |
| `admin` | USER, ADMIN | Everything `user` can do. It can also add, edit and delete sellers and products, edit and delete customers, change an order's status and delete orders. It can call `/api/**` too, for Postman. |
| `gateway` | GATEWAY | Only `/api/**`, with HTTP Basic. api-gateway signs in with it. |

Each entity's Pages table below has a "Who" column. "USER" there means any signed-in account with role USER, which `admin` also has.

- [x] One person adds Spring Security to `pom.xml` and runs Maven → Update Project, so Eclipse downloads it. Then they commit the `pom.xml`, and everyone else runs Maven → Update Project after pulling. There's no `-test` starter, since Postman tests the security.
  ```xml
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security</artifactId>
  </dependency>
  ```
- [x] The three passwords come from the `ADMIN_PASSWORD`, `USER_PASSWORD` and `GATEWAY_PASSWORD` environment variables, through `marketplace.security.admin-password=${ADMIN_PASSWORD}` and the like in `application.properties`. `SecurityConfig` reads them with `@Value`. The root README lists the accounts and which run configuration needs which variable.
- [x] `config/SecurityConfig` (`@Configuration`, `@EnableWebFluxSecurity`):
  - A `PasswordEncoder` bean (`BCryptPasswordEncoder`), and a `MapReactiveUserDetailsService` bean with the three accounts. Their passwords are encoded with that encoder.
  - `apiSecurity`: a `SecurityWebFilterChain` bean with `@Order(1)` and `securityMatcher(ServerWebExchangeMatchers.pathMatchers("/api/**"))`.
    - Every request needs role ADMIN or GATEWAY.
    - HTTP Basic is on.
    - CSRF is off, since api-gateway and Postman don't send a CSRF token.
  - `webSecurity`: a second chain with `@Order(2)` for everything else.
    - `/login` and `/css/**` are open to everyone.
    - The ADMIN routes from the Pages tables need role ADMIN. They're checked first, so `/sellers/new` isn't taken for a seller ID.
    - Every other page needs role USER.
    - The login form, logout and CSRF are on.
    - A signed-in account without the role gets the error page with 403. An `accessDeniedHandler` answers with a 403 `ResponseStatusException` instead of Spring's plain "Access Denied" text.
- [x] The week-12 recipe (`recipe_6_5_i`) chains `.and()`, which Spring Security 7 (part of Boot 4.1) removed. Write each part as a lambda instead, for example `http.authorizeExchange(ex -> ex.pathMatchers("/sellers/new").hasRole("ADMIN"))`.
- [x] `config/SecurityModelAdvice`, a `@ControllerAdvice(basePackages = "com.group7.marketplace.web")`. It's limited to the Thymeleaf controllers because `/api/**` has no CSRF token to read. It has three `@ModelAttribute` methods:
  - The CSRF token. Read the `Mono<CsrfToken>` stored in the exchange attributes under `CsrfToken.class.getName()`. Once it arrives, put the token back in the exchange attributes under `CsrfRequestDataValueProcessor.DEFAULT_CSRF_ATTR_NAME`. Every form with `th:action` then gets its hidden `_csrf` field by itself. Without this, every form POST answers 403 "An expected CSRF token cannot be found".
  - `isAdmin` and `username`, from `exchange.getPrincipal()`. The pages use them to show the user's name and to hide admin-only buttons with `th:if="${isAdmin}"`. Hiding a button only changes what users see. `SecurityConfig` is what blocks the request.
- [x] Logout is a small form with `th:action="@{/logout}" method="post"`, not a link, because it needs the CSRF token
- [x] The login page is Spring's default one. Our own Thymeleaf login page was optional (`GET /login` in `web/LoginController`, plus `formLogin(form -> form.loginPage("/login"))`), and we didn't need it.

## Sellers

### Fields

Class `model.Seller`, collection `sellers`.

| Field | Type | Rules |
| --- | --- | --- |
| `sellerId` | Integer | `@Id`, set by the service |
| `sellerName` | String | Required |
| `businessName` | String | Required |
| `email` | String | Required, valid email |
| `phone` | String | Required, 7 to 20 characters: digits, spaces, `+`, `-`, `(` and `)` |
| `businessAddress` | String | Required |
| `registrationDate` | LocalDate | Set by the service to today on create, kept on update |
| `status` | `SellerStatus`: `ACTIVE` or `INACTIVE` | Required, starts as `ACTIVE` |

### Rules

- Deleting a seller who still has products answers 409, for example "Seller 2 still has 3 products. Delete them first."

### REST endpoints

| Method | Path | Body | Answer |
| --- | --- | --- | --- |
| GET | `/api/sellers` | | 200, all sellers |
| GET | `/api/sellers/{id}` | | 200, or 404 |
| POST | `/api/sellers` | Seller | 201 with the saved seller, or 400 |
| PUT | `/api/sellers/{id}` | Seller | 200, 400 or 404 |
| DELETE | `/api/sellers/{id}` | | 204, 404, or 409 if the seller has products |

### Pages

| Route | Template | Who |
| --- | --- | --- |
| `GET /sellers` | `sellers/list.html`: table of sellers with View, Edit and Delete buttons | USER |
| `GET /sellers/{id}` | `sellers/details.html`: the seller and a table of their products | USER |
| `GET /sellers/new` and `POST /sellers` | `sellers/form.html`: add a seller | ADMIN |
| `GET /sellers/{id}/edit` and `POST /sellers/{id}` | `sellers/form.html`: edit a seller | ADMIN |
| `POST /sellers/{id}/delete` | Delete button on the list and details pages | ADMIN |

### Tasks

- [x] `model/SellerStatus` (enum) and `model/Seller` (`@Document(collection = "sellers")`) with the validation annotations
- [x] `repository/SellerRepository extends ReactiveMongoRepository<Seller, Integer>`, with `findFirstByOrderBySellerIdDesc()`
- [x] `service/SellerService`:
  - `getAll()`
  - `getById(id)`: 404 when missing
  - `create(seller)`: new ID and today's date
  - `update(id, seller)`: 404 when missing; keeps the ID and registration date
  - `delete(id)`: 404 when missing. 409 when `ProductRepository.countBySellerId(id)` is above 0, which needs the repository from the Products section.
- [x] `controller/SellerController` (`@RequestMapping("/api/sellers")`): the endpoints above, with `@Valid` on request bodies
- [x] `web/SellerWebController` and the three templates
- [x] Postman: a Sellers folder with one request per endpoint, plus one for each error code. The DELETE requests are in the Cleanup folder, which runs last.

## Products

### Fields

Class `model.Product`, collection `products`.

| Field | Type | Rules |
| --- | --- | --- |
| `productId` | Integer | `@Id`, set by the service |
| `productName` | String | Required |
| `description` | String | Required, at most 500 characters |
| `category` | String | Required. One of `Electronics`, `Clothing`, `Books`, `Home`, `Sports`, `Toys`. |
| `price` | Double | Required, more than 0 |
| `quantityAvailable` | Integer | Required, 0 or more |
| `imageUrl` | String | Optional. When given, it starts with `http://` or `https://`. |
| `sellerId` | Integer | Required. Must be an existing seller. |
| `status` | `ProductStatus`: `AVAILABLE`, `OUT_OF_STOCK` or `DISCONTINUED` | Required, starts as `AVAILABLE`. It follows the stock (see the rules below). |

### Rules

- The stock decides the status whenever a product is saved: on create, on update, when an order is placed and when one is cancelled.
  - 0 units and AVAILABLE becomes OUT_OF_STOCK.
  - More than 0 units and OUT_OF_STOCK becomes AVAILABLE.
  - DISCONTINUED never changes by itself.
  - Write this once, as `ProductService.applyStockStatus(product)`, and call it everywhere the stock changes.
- Creating a product, or moving one to another seller, needs that seller to exist (400) and be ACTIVE (409).
- Search: `name` matches any part of the product name, ignoring case. `category` must match exactly. Both are optional, and with neither you get every product.
- A product can be deleted even when old orders include it, because each order keeps its own copy of the name and price.

### REST endpoints

| Method | Path | Body | Answer |
| --- | --- | --- | --- |
| GET | `/api/products` | | 200, all products |
| GET | `/api/products/{id}` | | 200, or 404 |
| GET | `/api/products/seller/{sellerId}` | | 200 with that seller's products, or 404 if the seller doesn't exist |
| GET | `/api/products/search?name=&category=` | | 200, the matching products |
| POST | `/api/products` | Product | 201, 400, or 409 if the seller is INACTIVE |
| PUT | `/api/products/{id}` | Product | 200, 400, 404 or 409 |
| DELETE | `/api/products/{id}` | | 204, or 404 |

### Pages

| Route | Template | Who |
| --- | --- | --- |
| `GET /products` | `products/list.html`: table of products, with a search form (a name box and a category drop-down) | USER |
| `GET /products/{id}` | `products/details.html`, showing the image when `imageUrl` is set | USER |
| `GET /products/by-seller` | `products/by-seller.html`: pick a seller from a drop-down (`?sellerId=2`) and see their products | USER |
| `GET /products/new` and `POST /products` | `products/form.html`: add a product. The seller comes from a drop-down of ACTIVE sellers. | ADMIN |
| `GET /products/{id}/edit` and `POST /products/{id}` | `products/form.html`: edit a product. The drop-down also lists the product's current seller. | ADMIN |
| `POST /products/{id}/delete` | Delete button on the list and details pages | ADMIN |

### Tasks

- [x] `model/ProductStatus` (enum) and `model/Product` (`@Document(collection = "products")`)
- [x] `repository/ProductRepository` with these methods:
  - `findFirstByOrderByProductIdDesc()`
  - `findBySellerId(sellerId)` and `countBySellerId(sellerId)`
  - `findByProductNameContainingIgnoreCase(name)` and `findByCategory(category)`
  - `findByProductNameContainingIgnoreCaseAndCategory(name, category)`
- [x] `service/ProductService`: `getAll()`, `getById(id)`, `getBySeller(sellerId)`, `search(name, category)`, `create(product)`, `update(id, product)`, `delete(id)` and `applyStockStatus(product)`. `applyStockStatus` is `static`, so `OrderService` uses it without needing `ProductService`.
- [x] `controller/ProductController` (`@RequestMapping("/api/products")`). `search` takes both parameters as `@RequestParam(required = false)`.
- [x] `web/ProductWebController` and the four templates
- [x] Postman: a Products folder, including searches by name, by category and by both

## Customers

### Fields

Class `model.Customer`, collection `customers`.

| Field | Type | Rules |
| --- | --- | --- |
| `customerId` | Integer | `@Id`, set by the service |
| `firstName` | String | Required |
| `lastName` | String | Required |
| `email` | String | Required, valid email |
| `phone` | String | Required, same format as a seller's phone |
| `shippingAddress` | String | Required |
| `city` | String | Required |
| `country` | String | Optional |

### Rules

- Deleting a customer who has orders answers 409, for example "Customer 4 has 2 orders, so it cannot be deleted."

### REST endpoints

| Method | Path | Body | Answer |
| --- | --- | --- | --- |
| GET | `/api/customers` | | 200, all customers |
| GET | `/api/customers/{id}` | | 200, or 404 |
| POST | `/api/customers` | Customer | 201, or 400 |
| PUT | `/api/customers/{id}` | Customer | 200, 400 or 404 |
| DELETE | `/api/customers/{id}` | | 204, 404, or 409 if the customer has orders |

### Pages

| Route | Template | Who |
| --- | --- | --- |
| `GET /customers` | `customers/list.html`: table of customer profiles | USER |
| `GET /customers/{id}` | `customers/details.html`: the profile and the customer's order history | USER |
| `GET /customers/new` and `POST /customers` | `customers/form.html`: register a customer | USER |
| `GET /customers/{id}/edit` and `POST /customers/{id}` | `customers/form.html`: edit a customer | ADMIN |
| `POST /customers/{id}/delete` | Delete button. The pages don't have to offer it, but the REST API does. | ADMIN |

### Tasks

- [x] `model/Customer` (`@Document(collection = "customers")`)
- [x] `repository/CustomerRepository` with `findFirstByOrderByCustomerIdDesc()`
- [x] `service/CustomerService`: `getAll()`, `getById(id)`, `create(customer)`, `update(id, customer)` and `delete(id)`. `delete` answers 409 when `OrderRepository.countByCustomerId(id)` is above 0, which needs the repository from the Orders section.
- [x] `controller/CustomerController` (`@RequestMapping("/api/customers")`)
- [x] `web/CustomerWebController` and the three templates
- [x] Postman: a Customers folder

## Orders

### Fields

Class `model.CustomerOrder`, collection `orders`. It isn't called `Order`, so it doesn't clash with Spring's `@Order` annotation that `SecurityConfig` uses.

| Field | Type | Rules |
| --- | --- | --- |
| `orderId` | Integer | `@Id`, set by the service |
| `customerId` | Integer | Required. Must be an existing customer (400). |
| `items` | `List<OrderItem>` | At least one item (`@NotEmpty`, `@Valid`) |
| `totalAmount` | Double | Set by the service: the sum of the subtotals, rounded to cents |
| `orderDate` | LocalDateTime | Set by the service when the order is placed |
| `shippingAddress` | String | Optional when placing. If it's blank, the service copies the customer's shipping address and city. |
| `status` | `OrderStatus`: `PLACED`, `PROCESSING`, `SHIPPED`, `DELIVERED` or `CANCELLED` | Set by the service to `PLACED` |

Class `model.OrderItem`. Items are saved inside each order and have no collection of their own.

| Field | Type | Rules |
| --- | --- | --- |
| `productId` | Integer | Required |
| `productName` | String | Copied from the product by the service |
| `unitPrice` | Double | Copied from the product's price, so later price changes don't change old orders |
| `quantity` | Integer | Required, more than 0 |
| `subtotal` | Double | `unitPrice` × `quantity`, set by the service |

There are also two request classes: `model.OrderStatusRequest`, with a required `status`, and `model.OrderUpdateRequest`, with a required `shippingAddress`.

### Rules

1. Placing an order:
   - The customer must exist (400).
   - Every product must exist (400), and the same product can't appear twice (400).
   - Every product must be AVAILABLE (409).
   - Every quantity must fit the stock (409), for example "Only 3 units of Wireless Mouse are left."
   - Check every item before changing anything, so a refused order changes no stock. Load the products with `Flux.fromIterable(items).concatMap(...)`, which keeps the items' order, then `collectList()`. Check them all, and only then save.
   - Then go through the items. Copy each product's name and price into its item and work out the subtotal. Take the quantity out of the product's stock, and call `applyStockStatus`.
   - Finally, set `totalAmount`, `orderDate` and `status = PLACED`. If the shipping address is blank, fill it in from the customer.
2. Status changes go one step forward: PLACED → PROCESSING → SHIPPED → DELIVERED.
   - Anything else answers 409, for example "Order 5 cannot go from PLACED to DELIVERED."
   - CANCELLED can't be set this way. That's the cancel endpoint's job.
3. Cancelling works only from PLACED or PROCESSING (409 otherwise).
   - Each item's quantity goes back into stock, and `applyStockStatus` makes an OUT_OF_STOCK product AVAILABLE again.
   - Products deleted since the order was placed are skipped.
4. Editing changes only the shipping address, and only while the order is PLACED or PROCESSING (409 otherwise).
5. Only CANCELLED or DELIVERED orders can be deleted. Others answer 409: "Cancel the order before deleting it." That way, deleting an order never has to put stock back.

### REST endpoints

| Method | Path | Body | Answer |
| --- | --- | --- | --- |
| GET | `/api/orders` | | 200, all orders, newest first |
| GET | `/api/orders/{id}` | | 200, or 404 |
| GET | `/api/orders/customer/{customerId}` | | 200 with that customer's orders, newest first, or 404 if the customer doesn't exist |
| POST | `/api/orders` | Order (example below) | 201, 400 or 409 |
| PUT | `/api/orders/{id}` | `{ "shippingAddress": "..." }` | 200, 400, 404 or 409 |
| PATCH | `/api/orders/{id}/status` | `{ "status": "PROCESSING" }` | 200, 400, 404 or 409 |
| PATCH | `/api/orders/{id}/cancel` | | 200 with the CANCELLED order, 404 or 409 |
| DELETE | `/api/orders/{id}` | | 204, 404 or 409 |

Example of placing an order. The client sends only the customer, the products and the quantities:

```json
{
  "customerId": 1,
  "shippingAddress": "",
  "items": [
    { "productId": 2, "quantity": 3 },
    { "productId": 5, "quantity": 1 }
  ]
}
```

It gets back 201 with everything filled in:

```json
{
  "orderId": 6,
  "customerId": 1,
  "items": [
    { "productId": 2, "productName": "USB-C Charger", "unitPrice": 34.5, "quantity": 3, "subtotal": 103.5 },
    { "productId": 5, "productName": "Desk Lamp", "unitPrice": 45.0, "quantity": 1, "subtotal": 45.0 }
  ],
  "totalAmount": 148.5,
  "orderDate": "2026-12-08T14:30:05",
  "shippingAddress": "100 Main St, Toronto",
  "status": "PLACED"
}
```

### Pages

| Route | Template | Who |
| --- | --- | --- |
| `GET /orders` | `orders/list.html`: order history, newest first, filtered with a customer drop-down (`?customerId=1`) | USER |
| `GET /orders/{id}` | `orders/details.html`: the items, the total, the status and the buttons below | USER |
| `GET /orders/new` and `POST /orders` | `orders/new.html`: pick a customer and give a quantity for each product. A customer's page links here with `?customerId=` to pick them already. | USER |
| `POST /orders/{id}/status` | A button for the next status only, such as "Move to SHIPPED" | ADMIN |
| `POST /orders/{id}/cancel` | Cancel button, shown while the order is PLACED or PROCESSING | USER |
| `POST /orders/{id}/delete` | Delete button. The pages don't have to offer it, but the REST API does. | ADMIN |

The easiest Place Orders form:

- Back the form with a `CustomerOrder` whose `items` list has one row per AVAILABLE product. Each row has a quantity box that starts at 0 (`th:field="*{items[__${stat.index}__].quantity}"`).
- The controller drops the rows left at 0 and passes the rest to `OrderService`, which checks everything else.
- Don't put `@Valid` on this form, since the rows at 0 would fail `@Positive`.
- The total appears on the details page after placing. A few lines of JavaScript also show it while the user types.

### Tasks

- [x] `model/OrderStatus` (enum), `model/OrderItem`, `model/CustomerOrder` (`@Document(collection = "orders")`), `model/OrderStatusRequest` and `model/OrderUpdateRequest`
- [x] `repository/OrderRepository` with these methods:
  - `findFirstByOrderByOrderIdDesc()`
  - `findByCustomerIdOrderByOrderDateDesc(customerId)`
  - `countByCustomerId(customerId)`
  - for the full list, newest first: `findAll(Sort.by(Sort.Direction.DESC, "orderDate"))`
- [x] `service/OrderService`: `getAll()`, `getById(id)`, `getByCustomer(customerId)`, `placeOrder(order)`, `updateShippingAddress(id, request)`, `updateStatus(id, request)`, `cancel(id)` and `delete(id)`
- [x] `controller/OrderController` (`@RequestMapping("/api/orders")`), with `@PatchMapping` for the status and cancel endpoints
- [x] `web/OrderWebController` and the three templates
- [x] `OrderServiceTest`:
  - subtotals and the total are right
  - stock goes down, and a product that reaches 0 becomes OUT_OF_STOCK
  - not enough stock gives 409 and saves no product
  - each allowed status step works, and a skipped or backward step gives 409
  - cancelling puts the stock back and makes the product AVAILABLE again
  - cancelling a SHIPPED order gives 409, and so does deleting a PLACED one
- [x] Postman: an Orders folder. It places an order and cancels it, walks a second order through every status, and tries each 409 case.

## When the four entities are done

### Sample data

- [x] `config/DataSeeder implements CommandLineRunner`. When all four collections are empty (`count()` on each repository), it saves sample data with `saveAll`:
  - 3 sellers, one of them INACTIVE
  - at least 8 products covering all six categories. One has 0 units (OUT_OF_STOCK), and one is DISCONTINUED.
  - 4 customers
  - 5 orders, one in each status, whose subtotals and totals add up
- [x] Use made-up data only, such as `@example.com` emails and 555 phone numbers. This repo is public.
- [x] The seeder saves straight through the repositories and skips the service rules, so keep the sample data consistent by hand
- [x] Everyone shares one Atlas database, so the seeder only runs once for the whole group. To start over, someone deletes the four collections in Compass, after telling the group.
- [x] Before submission, export each collection from MongoDB Compass (Export Data, JSON format) into a `database/` folder at the repo root: `sellers.json`, `products.json`, `customers.json` and `orders.json`. That folder is the "MongoDB Database" deliverable.

### Testing

- [x] Unit tests cover the order rules only (`OrderServiceTest`), and the Postman collection covers everything else. Instructions.md asks for both unit tests and Postman API tests.
- [x] `OrderServiceTest` uses Mockito and StepVerifier, without Spring or a database: `@ExtendWith(MockitoExtension.class)`, `@Mock` for the repositories and `@InjectMocks` for the service. It's fast and can't touch the group's data. Mockito, JUnit and reactor-test already come with the test starters. In Eclipse: right-click it → Run As → JUnit Test.
- [x] A test that needs the real database copies the `@SpringBootTest` properties of `MarketplaceServiceApplicationTests`: a separate `marketplace-test` database, `eureka.client.enabled=false`, and dummy values for the three passwords. It then doesn't register with Eureka or need the password variables. Never call `deleteAll()` on the `marketplace` database.
- [x] Postman collection `postman/marketplace-service.postman_collection.json` at the repo root, with click-by-click steps in `postman/README.md`:
  - one folder per entity, plus a Cleanup folder that deletes what the run created
  - an `ms1` variable set to `http://localhost:8081`
  - a test on every request, so "Run collection" checks everything at once
  - Before adding requests, import the latest file from the repo. Afterwards, export it back over the file (Collection v2.1) and commit it.
- [x] Basic Auth with the `admin` account on the Postman collection. The three passwords are collection variables, empty in the file, and a Security folder checks the 401, 403 and 200 answers.

## Before submission

- [x] Header at the top of every file you wrote: Java classes, templates, `style.css` and `application.properties`.
  ```java
  /*
   * COMP303-402 Group 7, Final Group Project: Online Marketplace
   * Julian Sellanes (301494667), Josefina Sellanes (301494647),
   * Alice Huynh (301341638), Adrian Myers (301214610)
   * Submission date: 12/15/2026
   */
  ```
  In templates, write it as `<!-- ... -->` right after `<!DOCTYPE html>`. In `application.properties`, start each line with `#`.
- [x] Each method has a short comment saying what it does. Instructions.md says the method names and their comments count. Getters and setters can share one `// Getters and setters` line.
- [x] The `database/` export and the Postman collection are up to date