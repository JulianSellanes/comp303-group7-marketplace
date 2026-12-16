/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.marketplace.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Mono;

/** Spring Security: three accounts, HTTP Basic for the REST API and a login form for the pages. */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

	// The passwords come from environment variables, see application.properties
	@Value("${marketplace.security.admin-password}")
	private String adminPassword;

	@Value("${marketplace.security.user-password}")
	private String userPassword;

	@Value("${marketplace.security.gateway-password}")
	private String gatewayPassword;

	/** Hashes the passwords with BCrypt. */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/** The three accounts: admin (USER and ADMIN), user (USER) and gateway (GATEWAY, for api-gateway). */
	@Bean
	public MapReactiveUserDetailsService userDetailsService() {
		UserDetails admin = User.withUsername("admin").password(passwordEncoder().encode(adminPassword))
				.roles("USER", "ADMIN").build();
		UserDetails user = User.withUsername("user").password(passwordEncoder().encode(userPassword))
				.roles("USER").build();
		UserDetails gateway = User.withUsername("gateway").password(passwordEncoder().encode(gatewayPassword))
				.roles("GATEWAY").build();
		return new MapReactiveUserDetailsService(admin, user, gateway);
	}

	/** The REST API under /api: HTTP Basic, for admin (Postman) and gateway (api-gateway). */
	@Bean
	@Order(1)
	public SecurityWebFilterChain apiSecurity(ServerHttpSecurity http) {
		return http
				.securityMatcher(ServerWebExchangeMatchers.pathMatchers("/api/**"))
				.authorizeExchange(exchanges -> exchanges.anyExchange().hasAnyRole("ADMIN", "GATEWAY"))
				.httpBasic(Customizer.withDefaults())
				// Postman and api-gateway don't send a CSRF token
				.csrf(csrf -> csrf.disable())
				.build();
	}

	/** The pages: login form, logout, CSRF and a 403 error page, with the rules from the Pages tables in TODO.md. */
	@Bean
	@Order(2)
	public SecurityWebFilterChain webSecurity(ServerHttpSecurity http) {
		return http
				.authorizeExchange(exchanges -> exchanges
						.pathMatchers("/login", "/css/**").permitAll()
						// The ADMIN rules come first, so /sellers/new isn't taken for a seller ID
						.pathMatchers(HttpMethod.GET, "/sellers/new", "/sellers/*/edit", "/products/new",
								"/products/*/edit", "/customers/*/edit").hasRole("ADMIN")
						.pathMatchers(HttpMethod.POST, "/sellers", "/sellers/*", "/sellers/*/delete", "/products",
								"/products/*", "/products/*/delete", "/customers/*", "/customers/*/delete",
								"/orders/*/status", "/orders/*/delete").hasRole("ADMIN")
						.anyExchange().hasRole("USER"))
				.formLogin(Customizer.withDefaults())
				.logout(Customizer.withDefaults())
				.csrf(Customizer.withDefaults())
				// A signed-in account without the role gets Boot's error page (error/error.html) with 403.
				// The handler needs neither the request nor the error, so both parameters are unnamed (_).
				.exceptionHandling(handling -> handling.accessDeniedHandler(
						(_, _) -> Mono.error(new ResponseStatusException(HttpStatus.FORBIDDEN))))
				.build();
	}
}
