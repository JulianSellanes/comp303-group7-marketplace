/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Separate test database, and no Eureka registration
@SpringBootTest(properties = { "spring.mongodb.database=marketplace-test", "eureka.client.enabled=false" })
class MarketplaceServiceApplicationTests {

	/** Checks that the app starts. Its run configuration needs MONGODB_URI too. */
	@Test
	void contextLoads() {
	}

}
