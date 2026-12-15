/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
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
