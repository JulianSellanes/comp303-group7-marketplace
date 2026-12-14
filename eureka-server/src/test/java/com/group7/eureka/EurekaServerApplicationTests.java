/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.eureka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

// A free port, so the test doesn't clash with an eureka-server already running on 8761
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EurekaServerApplicationTests {

	@Value("${local.server.port}")
	private int port;

	/** Checks that the app, including the Eureka server, starts. */
	@Test
	void contextLoads() {
	}

	/** Checks that the registry API, GET /eureka/apps, answers 200. */
	@Test
	void registryEndpointAnswers() throws Exception {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/eureka/apps"))
				.header("Accept", "application/json")
				.GET()
				.build();

		HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

		assertEquals(200, response.statusCode());
		assertTrue(response.body().contains("applications"));
	}

}
