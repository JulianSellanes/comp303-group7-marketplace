package com.group7.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Checks that the whole application starts. Eureka is off so the test doesn't need eureka-server.
@SpringBootTest(properties = "eureka.client.enabled=false")
class ApiGatewayApplicationTests {

	// Passes when every bean can be created
	@Test
	void contextLoads() {
	}
}
