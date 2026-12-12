# eureka-server: TODO

Project 1: the Netflix Eureka discovery server, on port 8761. marketplace-service and api-gateway register here. api-gateway then asks Eureka where `marketplace-service` is running, so no project has another project's host or port in its code.

Dashboard: http://localhost:8761

Tick a box (`- [x]`) in the same commit as the work. The other guides: [marketplace-service](../marketplace-service/TODO.md), [api-gateway](../api-gateway/TODO.md), [react-client](../react-client/TODO.md).

## Already done

- [x] Spring Boot 4.1.3 project with the Eureka Server starter (Spring Cloud 2025.1.5)
- [x] `@EnableEurekaServer` on `EurekaServerApplication`. Without it, startup fails with "No qualifying bean of type TransportClientFactories".
- [x] `application.properties` sets `server.port=8761`. It also sets `eureka.client.register-with-eureka=false` and `eureka.client.fetch-registry=false`, so the server doesn't try to register with itself.
- [x] marketplace-service and api-gateway point at the server with `eureka.client.service-url.defaultZone=http://localhost:8761/eureka/`

## Setup

- [x] Add a comment above each property in `application.properties` saying what it does
- [x] Extend the comment on `EurekaServerApplication` to explain what `@EnableEurekaServer` turns on
- [x] `application.properties` sets `eureka.instance.hostname=localhost`, and `eureka.client.service-url.defaultZone` points at the server itself

## Checks

- [ ] Start eureka-server first. http://localhost:8761 shows the dashboard.
- [ ] Start marketplace-service and api-gateway. Within about 30 seconds, both are listed under "Instances currently registered with Eureka" with status UP.
- [ ] api-gateway reaches marketplace-service by its Eureka name. Its WebClient uses `http://marketplace-service`, never `localhost:8081` (see the [api-gateway guide](../api-gateway/TODO.md)).

## Optional

- [x] Self-preservation. With only two services, the dashboard can show a red "EMERGENCY! EUREKA MAY BE INCORRECTLY CLAIMING INSTANCES ARE UP WHEN THEY'RE NOT" banner, and a stopped service can stay listed for a long time. That's Eureka's self-preservation mode, and it's normal. If it gets in the way of the demo, add `eureka.server.enable-self-preservation=false` and `eureka.server.eviction-interval-timer-in-ms=5000`. Stopped services are then removed after a couple of minutes. The dashboard will warn that self-preservation is turned off, which is expected.
- [ ] Load balancing, as an innovation point. Copy marketplace-service's run configuration, add the program argument `--server.port=8083` on its Arguments tab, and run both. The dashboard shows two MARKETPLACE-SERVICE instances, and api-gateway's load balancer spreads its requests between them.

## Testing

- [ ] `EurekaServerApplicationTests` (context loads) passes. Right-click it, then Run As → JUnit Test.
- [ ] `registryEndpointAnswers` in the same class passes: `GET /eureka/apps` answers 200. The test runs on a random port, so it works even while eureka-server is running on 8761.

## If something goes wrong

- Another service logs "Connect to http://localhost:8761 failed": eureka-server isn't running yet. Start it. The service retries every 30 seconds and registers by itself.
- "Port 8761 was already in use": an earlier eureka-server is still running. Stop it with the red square in Eclipse's Console view.

## Before submission

- [x] Header at the top of each file in this project, as Instructions.md asks. The student numbers and submission date are still placeholders and need filling in. That's `EurekaServerApplication.java`, `EurekaServerApplicationTests.java` and `application.properties`.
  ```java
  /*
   * COMP303-402 Group 7, Final Group Project: Online Marketplace
   * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
   * Alice Huynh (<student number>), Adrian Myers (<student number>)
   * Submission date: <date>
   */
  ```
  In `application.properties`, write the same lines starting with `#`.