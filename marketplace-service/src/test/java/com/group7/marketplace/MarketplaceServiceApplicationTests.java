/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */
package com.group7.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = { "spring.mongodb.database=marketplace-test", "eureka.client.enabled=false" })
class MarketplaceServiceApplicationTests {

    // Verifies that context loads.
	@Test
	void contextLoads() {
	}

}
