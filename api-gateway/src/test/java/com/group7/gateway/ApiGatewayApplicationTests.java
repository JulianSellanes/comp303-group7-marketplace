package com.group7.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Checks that the whole application starts. Eureka is off and the password is a dummy,
// so the test needs neither eureka-server nor GATEWAY_PASSWORD.
@SpringBootTest(properties = { "eureka.client.enabled=false", "marketplace.service.password=test" })
class ApiGatewayApplicationTests {

	// Passes when every bean can be created
	@Test
	void contextLoads() {
	}
}
