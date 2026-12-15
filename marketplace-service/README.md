# Marketplace service

Reactive Spring Boot service on port 8081. Configure `MONGODB_URI` with the Atlas connection string before starting the application. The app registers with Eureka at `http://localhost:8761/eureka/`.

## Demo accounts

These are deliberately public, made-up demo passwords. Change them only as a coordinated team update because the gateway and Postman collection also use credentials.

| Username | Password | Access |
| --- | --- | --- |
| `user` | `user123` | Marketplace pages, customer registration, order placement and cancellation |
| `admin` | `admin123` | All pages and `/api/**` |
| `gateway` | `gateway123` | `/api/**` |

Import `postman/marketplace-service.postman_collection.json` into Postman and run the service before sending requests.
