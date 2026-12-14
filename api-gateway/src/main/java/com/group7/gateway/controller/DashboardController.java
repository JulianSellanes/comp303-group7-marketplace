package com.group7.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.group7.gateway.model.DashboardSummary;
import com.group7.gateway.service.DashboardService;

import reactor.core.publisher.Mono;

// The dashboard endpoint. Only the gateway has it: it combines four calls to marketplace-service.
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
	private final DashboardService dashboardService;

	// Spring passes in the DashboardService
	public DashboardController(DashboardService dashboardService) {
		this.dashboardService = dashboardService;
	}

	// GET /api/dashboard: counts, orders per status and low-stock products
	@GetMapping
	public Mono<DashboardSummary> getSummary() {
		return dashboardService.getSummary();
	}
}
