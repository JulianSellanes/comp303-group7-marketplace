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
|Julian Sellanes|  |
|Josefina Sellanes|  |
|Alice Huynh|  |
|Adrian Myers|  |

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

## MongoDB connection

marketplace-service uses one shared MongoDB Atlas database called `marketplace`. Its `application.properties` only contains `spring.mongodb.uri=${MONGODB_URI}`, so the password never goes into git.

1. Ask Julian in the group chat for the connection string. Also send them your public IP address so they can add it under **Network Access** in Atlas. Without that, the connection times out.
2. Run marketplace-service once with **Run As → Spring Boot App**, so Eclipse creates its run configuration.
3. Go to **Run → Run Configurations…** and select the marketplace-service entry. On the **Environment** tab, click **Add…** and enter Name `MONGODB_URI` and Value the connection string. Then click **Apply**.
4. If you run `MarketplaceServiceApplicationTests`, add the same variable to its JUnit run configuration. Otherwise the test can't start.

Never paste the real connection string into `application.properties` or any other file in this repo.

## Running everything

Start them in this order:

1. **eureka-server**, then open http://localhost:8761 to see the Eureka dashboard.
2. **marketplace-service**. Its Thymeleaf pages are served at http://localhost:8081.
3. **api-gateway**. Within about 30 seconds, MARKETPLACE-SERVICE and API-GATEWAY appear on the dashboard under "Instances currently registered with Eureka".
4. **react-client**: in a terminal inside `react-client`, run `npm run dev` and open http://localhost:5173.

React only talks to api-gateway on port 8082, never to marketplace-service directly.

A service might start before eureka-server is up. In that case it logs "Connect to http://localhost:8761 failed" and keeps retrying every 30 seconds, then registers once the server is running.

## When dependencies change

- If `react-client/package.json` changed after you pull, run `npm install` in `react-client` again.
- If a `pom.xml` changed, right-click that project in Eclipse and choose **Maven → Update Project** (Alt+F5).

## Marketplace service demo accounts

These made-up credentials are for the public project demo:

- user / user123: signed-in marketplace user
- admin / admin123: administrator and Postman API account
- gateway / gateway123: API gateway Basic Auth account

Change the credentials in marketplace-service/src/main/resources/application.properties and update the gateway and Postman settings together if they change.
