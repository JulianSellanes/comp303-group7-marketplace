/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.reactive.result.view.CsrfRequestDataValueProcessor;
import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@ControllerAdvice(basePackages = "com.group7.marketplace.web")
public class SecurityModelAdvice {
	
	@ModelAttribute
    // Exposes the CSRF token for Thymeleaf form submissions.
	public Mono<CsrfToken> csrfToken(ServerWebExchange exchange) {
	    Mono<CsrfToken> csrfToken =
	            exchange.getAttribute(CsrfToken.class.getName());

	    return csrfToken.doOnSuccess(token ->
	            exchange.getAttributes().put(
	                    CsrfRequestDataValueProcessor.DEFAULT_CSRF_ATTR_NAME,
	                    token
	            )
	    );
	}
	
	@ModelAttribute("username")
    // Adds the signed-in username to each web page model.
	public Mono<String> username(ServerWebExchange exchange) {
	    return exchange.getPrincipal()
	            .map(principal -> principal.getName());
	}
	
	@ModelAttribute("isAdmin")
    // Adds the administrator flag used to hide privileged controls.
	public Mono<Boolean> isAdmin(ServerWebExchange exchange) {
	    return exchange.getPrincipal()
	            .map(principal -> principal instanceof Authentication auth
	                    && auth.getAuthorities().stream()
	                    .anyMatch(authority ->
	                            authority.getAuthority().equals("ROLE_ADMIN"))
	            )
	            .defaultIfEmpty(false);
	}


}
