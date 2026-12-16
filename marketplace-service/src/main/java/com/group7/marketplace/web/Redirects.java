/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.web;

import java.nio.charset.StandardCharsets;

import org.springframework.web.util.UriUtils;

/**
 * Builds the redirects the pages use after a form. WebFlux has no flash attributes, so the message goes
 * in the URL, and the messages fragment in fragments.html shows it.
 */
public class Redirects {

	/** Redirects to the path with a message for the green box, such as "Seller 4 saved." */
	public static String withMessage(String path, String text) {
		return "redirect:" + path + "?message=" + UriUtils.encode(text, StandardCharsets.UTF_8);
	}

	/** Redirects to the path with a message for the red box, such as a 409 from a service. */
	public static String withError(String path, String text) {
		return "redirect:" + path + "?error=" + UriUtils.encode(text, StandardCharsets.UTF_8);
	}
}
