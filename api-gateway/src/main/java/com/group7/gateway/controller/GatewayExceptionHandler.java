/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */
package com.group7.gateway.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

// Turns every error into JSON shaped like marketplace-service's: { "status":..., "message":... }
@RestControllerAdvice
public class GatewayExceptionHandler {
	private static final Logger log = LoggerFactory.getLogger(GatewayExceptionHandler.class);
	private static final String UNAVAILABLE = "marketplace-service is not available. Try again in a minute.";
	
	// Builds the { "status": ..., "message": ... }
	private ResponseEntity<?> error(int status, String message) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", status);
		body.put("message", message);
		return ResponseEntity.status(status).body(body);
	}
	
	// marketplace-service answered but with an error status
	@ExceptionHandler(WebClientResponseException.class)
	public ResponseEntity<?> handleErrorResponse(WebClientResponseException ex) {
		int status = ex.getStatusCode().value();
		
		if(status == 401 || status == 403) {
			return error(502, "api-gateway could not sign in to marketplace-service.");
		}
		if(status == 503) {
			log.warn("marketplace-service call returned 503: {}", ex.getMessage());
			return error(503, UNAVAILABLE);
		}
		if(ex.getStatusCode().is5xxServerError()) {
			return error(502, "marketplace-service had an error.");
		}
		
		// 400, 404, 409...: pass marketplace-service's JSON on unchanged
		return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(ex.getResponseBodyAsString());
	}
	
	// maerketplace-service never answered (stopped, or the connection failed)
	@ExceptionHandler(WebClientRequestException.class)
		public ResponseEntity<?> handleNoAnswer(WebClientRequestException ex){
			log.warn("Could not reach marketplace-service: {}", ex.getMessage(), ex);
			return error(503, UNAVAILABLE);
		}
	
	// The request to the gateway itself was wrong: broken JSON, /api/sellers/abc, an unknown path
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<?> handleBadRequest(ResponseStatusException ex) {
		String message = ex.getReason() != null ? ex.getReason() : "The request is not valid.";
		return error(ex.getStatusCode().value(), message);
	}

	// Anything unexpected
	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> handleOther(Exception ex) {
		log.error("Unexpected error in api-gateway", ex);
		return error(500, "Something went wrong in api-gateway.");
	}
}
