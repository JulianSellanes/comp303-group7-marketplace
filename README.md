# comp303-group7-marketplace
Comp303-402 Group7 Marketplace

Online Marketplace Management System for the COMP303 final group project: a Eureka discovery server, two Spring Boot microservices and a React client.

## Projects

| Folder | What it is | Port |
| --- | --- | --- |
| `eureka-server` | Project 1: Netflix Eureka discovery server | 8761 |
| `marketplace-service` | Project 2: Microservice 1, Spring WebFlux + reactive MongoDB + Thymeleaf | 8081 |
| `api-gateway` | Project 3: Microservice 2, Spring WebFlux + WebClient, the only backend React calls | 8082 |
| `react-client` | Project 4: React app built with Vite | 5173 |

Both microservices register with Eureka, and api-gateway finds marketplace-service by its name, `marketplace-service`.

## Team

| Member | Owns |
| --- | --- |
| Julian Sellanes | Team lead. marketplace-service: REST API, security, Thymeleaf pages, sample data and OrderServiceTest. |
| Josefina Sellanes | eureka-server, with its registry test |
| Alice Huynh | api-gateway: WebClient through Eureka, error handling, the dashboard endpoint |
| Adrian Myers | react-client: Customers and Orders pages |

## What you need installed

- **JDK 25**, because all three Spring projects compile for Java 25. Recent Eclipse versions include it. You can check under Window → Preferences → Java → Installed JREs.
- **Eclipse** with Spring Tools, so you get Run As → Spring Boot App.
- **Node.js 20.19+ or 22.12+** and **VS Code**, for the React app. Vite won't start on older Node versions.
- **Git**

Versions used: Spring Boot 4.1.3, Spring Cloud 2025.1.5, React 19, Vite 7.

## First-time setup

1. Clone the repo.
2. In Eclipse, go to **File → Import → Maven → Existing Maven Projects**. Choose the repo folder as the Root Directory and click Finish. Eclipse finds all three projects: `eureka-server`, `marketplace-service` and `api-gateway`.
3. For React, open a terminal in `react-client` and run:
   ```
   npm install
   ```

## Environment variables

The MongoDB connection string and the passwords never go into git. Each service reads them from environment variables, which you set in its Eclipse run configuration. For example, marketplace-service's `application.properties` only has `spring.mongodb.uri=${MONGODB_URI}` for the shared MongoDB Atlas database, `marketplace`.

| Run configuration | Variables |
| --- | --- |
| marketplace-service | `MONGODB_URI`, `ADMIN_PASSWORD`, `USER_PASSWORD` and `GATEWAY_PASSWORD` |
| api-gateway | `GATEWAY_PASSWORD`, with the same value as marketplace-service's |
| `MarketplaceServiceApplicationTests` (JUnit) | `MONGODB_URI` |

1. Ask Julian in the group chat for the values. Also send them your public IP address so they can add it under **Network Access** in Atlas. Without that, the connection times out.
2. Run marketplace-service and api-gateway once each with **Run As → Spring Boot App**, so Eclipse creates their run configurations. They stop at startup with "Could not resolve placeholder" and the name of the missing variable, until you add it.
3. Go to **Run → Run Configurations…** and select the marketplace-service entry. On the **Environment** tab, click **Add…** once for each variable and enter its Name and Value. Then click **Apply**.
4. Do the same for api-gateway.
5. If you run `MarketplaceServiceApplicationTests`, add `MONGODB_URI` to its JUnit run configuration. The test uses dummy passwords, so it doesn't need the other three.

Never paste the real connection string or a real password into `application.properties` or any other file in this repo.

### Accounts

marketplace-service has three accounts. Their passwords are the three password variables above.

| Account | Roles | What it can do |
| --- | --- | --- |
| `admin` | USER and ADMIN | Every page and every action, plus the REST API, which Postman uses |
| `user` | USER | The pages, without the admin-only actions such as adding sellers and products |
| `gateway` | GATEWAY | Only the REST API under `/api`, with HTTP Basic. api-gateway signs in with it. |

### Using your own MongoDB

Anyone without access to our Atlas database can point marketplace-service at their own MongoDB server instead, such as one running on their PC:

1. In marketplace-service's run configuration, set `MONGODB_URI` to that server's connection string, such as `mongodb://localhost:27017`. Use the same value in `MarketplaceServiceApplicationTests`' run configuration if you run it. The database name, `marketplace`, comes from `application.properties`.
2. Choose any values for `ADMIN_PASSWORD`, `USER_PASSWORD` and `GATEWAY_PASSWORD`, and give api-gateway the same `GATEWAY_PASSWORD`. You sign in to the pages as `admin` or `user` with the password you chose.
3. Start everything as in [Running everything](#running-everything). On its first start, marketplace-service finds the database empty and saves the sample data by itself. Its console shows "Sample data saved: 3 sellers, 9 products, 4 customers and 5 orders."

The same sample data is in `database/` as JSON, if you'd rather import it with Compass. See [database/README.md](database/README.md).

## Running everything

Start them in this order, once their run configurations have the environment variables above:

1. **eureka-server**, then open http://localhost:8761 to see the Eureka dashboard.
2. **marketplace-service**. Its Thymeleaf pages are served at http://localhost:8081, where you sign in with one of the accounts above.
3. **api-gateway**. Within about 30 seconds, MARKETPLACE-SERVICE and API-GATEWAY appear on the dashboard under "Instances currently registered with Eureka".
4. **react-client**: in a terminal inside `react-client`, run `npm run dev` and open http://localhost:5173.

React only talks to api-gateway on port 8082, never to marketplace-service directly.

A service might start before eureka-server is up. In that case it logs "Connect to http://localhost:8761 failed" and keeps retrying every 30 seconds, then registers once the server is running.

## When dependencies change

- If `react-client/package.json` changed after you pull, run `npm install` in `react-client` again.
- If a `pom.xml` changed, right-click that project in Eclipse and choose **Maven → Update Project** (Alt+F5).
