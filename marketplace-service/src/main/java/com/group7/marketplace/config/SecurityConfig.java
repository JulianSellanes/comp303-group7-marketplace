/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${marketplace.security.user-password}")
    private String userPassword;

    @Value("${marketplace.security.admin-password}")
    private String adminPassword;

    @Value("${marketplace.security.gateway-password}")
    private String gatewayPassword;

    @Bean
    // Creates the encoder used for configured demo passwords.
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    // Registers the user, administrator, and gateway accounts.
    public MapReactiveUserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails user = User.builder()
                .username("user")
                .password(encoder.encode(userPassword))
                .roles("USER")
                .build();

        UserDetails admin = User.builder()
                .username("admin")
                .password(encoder.encode(adminPassword))
                .roles("USER", "ADMIN")
                .build();

        UserDetails gateway = User.builder()
                .username("gateway")
                .password(encoder.encode(gatewayPassword))
                .roles("GATEWAY")
                .build();

        return new MapReactiveUserDetailsService(user, admin, gateway);
    }

    @Bean
    @Order(1)
    // Protects API routes with Basic authentication and role checks.
    public SecurityWebFilterChain apiSecurity(ServerHttpSecurity http) {
        return http
                .securityMatcher(ServerWebExchangeMatchers.pathMatchers("/api/**"))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        .anyExchange().hasAnyRole("ADMIN", "GATEWAY")
                )
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    @Order(2)
    // Protects browser pages with form login, CSRF, and role checks.
    public SecurityWebFilterChain webSecurity(ServerHttpSecurity http) {
        return http
                .authorizeExchange(ex -> ex
                        .pathMatchers("/login", "/css/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/sellers/new", "/sellers/*/edit", "/products/new", "/products/*/edit", "/customers/*/edit").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.POST, "/sellers", "/sellers/*", "/sellers/*/delete", "/products", "/products/*", "/products/*/delete", "/customers/*", "/customers/*/delete", "/orders/*/status", "/orders/*/delete").hasRole("ADMIN")
                        .anyExchange().hasRole("USER")
                )
                .formLogin(form -> form
                		.loginPage("/login"))
                .logout(Customizer.withDefaults())
                .csrf(Customizer.withDefaults())
                .build();
    }
}
