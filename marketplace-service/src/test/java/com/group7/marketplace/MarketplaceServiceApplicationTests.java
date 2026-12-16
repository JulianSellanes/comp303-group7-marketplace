/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Separate test database, no Eureka registration, and dummy passwords instead of the environment variables
@SpringBootTest(properties = { "spring.mongodb.database=marketplace-test", "eureka.client.enabled=false",
		"marketplace.security.admin-password=test", "marketplace.security.user-password=test",
		"marketplace.security.gateway-password=test" })
class MarketplaceServiceApplicationTests {

	/** Checks that the app starts. Its run configuration needs MONGODB_URI too. */
	@Test
	void contextLoads() {
	}

}
