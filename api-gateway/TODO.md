# api-gateway: TODO

Microservice 2 (Project 3), on port 8082. It's the only backend react-client talks to. It keeps no data of its own: each endpoint forwards the request to marketplace-service with WebClient and returns the answer. It finds marketplace-service through Eureka, by the name `marketplace-service`.

The endpoints use the same paths, bodies and status codes as marketplace-service's REST API. The field lists and rules in the [marketplace-service guide](../marketplace-service/TODO.md) are the contract here too. Business rules stay in marketplace-service, and the gateway doesn't check them again.

Tick a box (`- [x]`) in the same commit as the work. The other guides: [eureka-server](../eureka-server/TODO.md), [marketplace-service](../marketplace-service/TODO.md), [react-client](../react-client/TODO.md).

## Already done

- [x] Spring Boot 4.1.3 project with Reactive Web (WebFlux on Netty), Eureka Discovery Client and DevTools. The Eureka client brings the Spring Cloud load balancer that `@LoadBalanced` needs.
- [x] Port 8082. It registers with Eureka as `api-gateway`.

## Shared setup

- [x] Packages under `com.group7.gateway`:
  - `model`: plain copies of marketplace-service's entities
  - `client`: one class per entity that calls marketplace-service with WebClient
  - `service`: `DashboardService`
  - `controller`: REST controllers and `GatewayExceptionHandler`
  - `config`: `WebClientConfig` and `CorsConfig`
- [x] Add to `application.properties`:
  ```properties
  # marketplace-service's Eureka name, not a host. The load balancer swaps in the real address.
  marketplace.service.url=http://marketplace-service
  # The account that marketplace-service's SecurityConfig created for api-gateway
  marketplace.service.username=gateway
  # From the GATEWAY_PASSWORD environment variable, the same password marketplace-service has for gateway
  marketplace.service.password=${GATEWAY_PASSWORD}
  ```
  api-gateway's run configuration needs `GATEWAY_PASSWORD`, see the root README.
- [x] `config/WebClientConfig`:
  - A `WebClient.Builder` bean marked `@LoadBalanced` (`org.springframework.cloud.client.loadbalancer.LoadBalanced`). It turns `http://marketplace-service` into the host and port Eureka has for it.
  - A `WebClient` bean built from that builder with `baseUrl(...)` and `defaultHeaders(h -> h.setBasicAuth(username, password))`. The three values are read with `@Value`.
- [x] `config/CorsConfig` lets the React dev server at `http://localhost:5173` call `/api/**`.
  - Use a `CorsWebFilter` bean or `WebFluxConfigurer.addCorsMappings`.
  - List the allowed methods yourself: GET, POST, PUT, PATCH, DELETE and OPTIONS. The default list leaves out PUT, PATCH and DELETE, and the browser then blocks those calls with a CORS error.
  - The lectures put `@CrossOrigin` on each controller instead, which also works.
- [x] `model` classes: `Seller`, `Product`, `Customer`, `CustomerOrder`, `OrderItem`, `OrderStatusRequest` and `OrderUpdateRequest`.
  - Use the same field names as marketplace-service.
  - Leave out the validation annotations.
  - Keep statuses, categories and dates as `String`. The gateway only passes them on, so a new value in marketplace-service can't break it.
  - The Jackson 3 notes from the marketplace-service guide apply here too: only the empty constructor, plus `@JsonPropertyOrder`.
- [x] Each client method uses `retrieve()` with `bodyToMono` or `bodyToFlux`. Controllers return that `Mono` or `Flux` directly. Put `@ResponseStatus(HttpStatus.CREATED)` on POST and `@ResponseStatus(HttpStatus.NO_CONTENT)` on DELETE, so the status codes match marketplace-service.
- [x] `controller/GatewayExceptionHandler` (`@RestControllerAdvice`). Its errors use the same JSON shape as marketplace-service: `status` plus `message`.

| What happened | Exception | Answer |
| --- | --- | --- |
| marketplace-service answered with a 4xx other than 401 and 403, such as 400, 404 or 409 | `WebClientResponseException` | The same status, with marketplace-service's JSON body unchanged (`getResponseBodyAsString()`). React then gets the original message and field errors. |
| marketplace-service refused the gateway's account (401 or 403) | `WebClientResponseException` | 502 Bad Gateway: "api-gateway could not sign in to marketplace-service." |
| Eureka has no running marketplace-service, so the load balancer answers 503 | `WebClientResponseException` | 503 Service Unavailable: "marketplace-service is not available. Try again in a minute." |
| marketplace-service answered with another 5xx | `WebClientResponseException` | 502: "marketplace-service had an error." |
| marketplace-service is registered but doesn't answer | `WebClientRequestException` | 503, with the same message as above |
| Anything else | `Exception` | 500 with a short message |

## Sellers

Same endpoints as [Sellers in marketplace-service](../marketplace-service/TODO.md#sellers).

- [x] `model/Seller`
- [x] `client/SellerClient`: `getAll()`, `getById(id)`, `create(seller)`, `update(id, seller)` and `delete(id)`, each calling the matching `/api/sellers` endpoint
- [x] `controller/SellerController` (`@RequestMapping("/api/sellers")`): GET the list, GET `/{id}`, POST, PUT `/{id}` and DELETE `/{id}`
- [ ] `SellerControllerTest`: `@WebFluxTest(SellerController.class)` with `@MockitoBean SellerClient` and `WebTestClient`. `@WebFluxTest` picks up `GatewayExceptionHandler` by itself. Test that:
  - a valid POST gives 201
  - a 404 `WebClientResponseException` from the client reaches the caller as 404, with the same JSON
- [x] Postman: a Sellers folder

## Products

Same endpoints as [Products in marketplace-service](../marketplace-service/TODO.md#products).

- [x] `model/Product`
- [x] `client/ProductClient`: `getAll()`, `getById(id)`, `getBySeller(sellerId)`, `search(name, category)`, `create(product)`, `update(id, product)` and `delete(id)`. `search` passes on only the parameters it got, with `queryParamIfPresent` in the `uri(...)` builder.
- [x] `controller/ProductController` (`@RequestMapping("/api/products")`): the five CRUD endpoints, plus GET `/seller/{sellerId}` and GET `/search?name=&category=`
- [ ] `ProductControllerTest`
- [x] Postman: a Products folder, including the searches

## Customers

Same endpoints as [Customers in marketplace-service](../marketplace-service/TODO.md#customers).

- [x] `model/Customer`
- [x] `client/CustomerClient`: `getAll()`, `getById(id)`, `create(customer)`, `update(id, customer)` and `delete(id)`
- [x] `controller/CustomerController` (`@RequestMapping("/api/customers")`): GET the list, GET `/{id}`, POST, PUT `/{id}` and DELETE `/{id}`
- [ ] `CustomerControllerTest`
- [x] Postman: a Customers folder

## Orders

Same endpoints as [Orders in marketplace-service](../marketplace-service/TODO.md#orders).

- [x] `model/CustomerOrder`, `model/OrderItem`, `model/OrderStatusRequest` and `model/OrderUpdateRequest`
- [x] `client/OrderClient`: `getAll()`, `getById(id)`, `getByCustomer(customerId)`, `placeOrder(order)`, `updateShippingAddress(id, request)`, `updateStatus(id, request)`, `cancel(id)` and `delete(id)`
- [x] `controller/OrderController` (`@RequestMapping("/api/orders")`). Its endpoints:
  - GET the list, GET `/{id}` and GET `/customer/{customerId}`
  - POST, and PUT `/{id}`
  - PATCH `/{id}/status` and PATCH `/{id}/cancel`
  - DELETE `/{id}`
- [ ] `OrderControllerTest`: a 409 from marketplace-service (not enough stock) reaches the caller as 409, with the same message
- [x] Postman: an Orders folder

## Dashboard (only in the gateway)

This is the one endpoint marketplace-service doesn't have. It shows the gateway combining calls reactively instead of only forwarding them, which can count as an innovation point. React's dashboard page uses it.

- [x] `service/DashboardService` makes the four list calls at the same time with `Mono.zip` and builds the answer from them
- [x] `controller/DashboardController`: `GET /api/dashboard`
  ```json
  {
    "sellers": 3,
    "products": 8,
    "customers": 4,
    "orders": 5,
    "ordersByStatus": { "PLACED": 1, "PROCESSING": 1, "SHIPPED": 1, "DELIVERED": 1, "CANCELLED": 1 },
    "lowStockProducts": []
  }
  ```
  `lowStockProducts` holds the full product objects that have 5 units or fewer and aren't DISCONTINUED.
- [ ] `DashboardServiceTest`: with mocked clients, the counts, the status totals and the low-stock list are right

## Error handling checks

- [ ] Stop marketplace-service. Every endpoint answers 503 with the JSON message, and the gateway keeps running. Start it again, and everything works once it has registered.
- [ ] Set a wrong `GATEWAY_PASSWORD` in api-gateway's run configuration, and the endpoints answer 502
- [ ] A 400, a 404 and a 409 from marketplace-service reach Postman unchanged
- [ ] With React running, a PUT, a PATCH and a DELETE work without CORS errors in the browser console
- [ ] Optional: a timeout on the calls (`.timeout(Duration.ofSeconds(5))`), answered with 504 Gateway Timeout

## Optional: MongoDB

Instructions.md lets Microservice 2 use MongoDB for extra data, such as an access log or cached product data. The main records have to stay in marketplace-service. If the group wants it:

1. Add the Reactive MongoDB starter, and `spring.mongodb.uri=${MONGODB_URI}` with its own database name, for example `gateway`.
2. Write a `WebFilter` that saves each request's method, path, status and time in an `api_logs` collection.
3. Add `MONGODB_URI` to this project's run configuration too.

## Testing

- [x] In `ApiGatewayApplicationTests`, use `@SpringBootTest(properties = "eureka.client.enabled=false")` so the test doesn't try to reach Eureka
- [x] Postman collection `postman/api-gateway.postman_collection.json` at the repo root:
  - one folder per entity, plus the dashboard
  - every request against a `gateway` variable set to `http://localhost:8082`, with no credentials
  - Import the latest file before adding requests. Afterwards, export it back over the file (Collection v2.1).

## Before submission

- [x] Header at the top of every file you wrote: Java classes and `application.properties`.
  ```java
  /*
   * COMP303-402 Group 7, Final Group Project: Online Marketplace
   * Julian Sellanes (301494667), Josefina Sellanes (301494647),
   * Alice Huynh (301341638), Adrian Myers (301214610)
   * Submission date: <date>
   */
  ```
  In `application.properties`, start each line with `#`.
- [x] Each method has a comment saying what it does
- [x] The Postman collection is up to date