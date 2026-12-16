/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.reactive.result.view.CsrfRequestDataValueProcessor;
import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/** Adds the CSRF token and the signed-in user to every Thymeleaf page. Not used by the REST API. */
@ControllerAdvice(basePackages = "com.group7.marketplace.web")
public class SecurityModelAdvice {

	/** Puts the CSRF token where Thymeleaf looks for it, so every th:action form gets its hidden _csrf field. */
	@ModelAttribute("csrfToken")
	public Mono<CsrfToken> csrfToken(ServerWebExchange exchange) {
		// Spring Security stores the token as a Mono, and Thymeleaf needs the token itself under "_csrf"
		Mono<CsrfToken> token = exchange.getAttribute(CsrfToken.class.getName());
		return token.doOnNext(value -> exchange.getAttributes()
				.put(CsrfRequestDataValueProcessor.DEFAULT_CSRF_ATTR_NAME, value));
	}

	/** The signed-in user's name, shown in the navigation. */
	@ModelAttribute("username")
	public Mono<String> username(ServerWebExchange exchange) {
		return exchange.getPrincipal().map(principal -> principal.getName());
	}

	/** True when the signed-in account has the ADMIN role. The pages use it to hide the admin buttons. */
	@ModelAttribute("isAdmin")
	public Mono<Boolean> isAdmin(ServerWebExchange exchange) {
		return exchange.getPrincipal()
				.map(principal -> principal instanceof Authentication authentication
						&& authentication.getAuthorities().stream()
								.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")))
				.defaultIfEmpty(false);
	}
}
