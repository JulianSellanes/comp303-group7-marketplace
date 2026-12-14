/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (<student number>)
 * Submission date: <date>
 */
package com.group7.marketplace.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;

/** Turns REST API errors into JSON. The Thymeleaf pages are left out and show their own errors. */
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

	/** Validation errors: 400 with one message per field, sorted by field name. */
	@ExceptionHandler(WebExchangeBindException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(WebExchangeBindException ex) {
		Map<String, String> errors = new TreeMap<>();
		for (FieldError error : ex.getFieldErrors()) {
			errors.put(error.getField(), error.getDefaultMessage());
		}
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", HttpStatus.BAD_REQUEST.value());
		body.put("message", "Validation failed.");
		body.put("errors", errors);
		return ResponseEntity.badRequest().body(body);
	}

	/** Service errors and unreadable requests, such as broken JSON, keep their own status code. */
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, Object>> handleStatus(ResponseStatusException ex) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("status", ex.getStatusCode().value());
		body.put("message", ex.getReason());
		return ResponseEntity.status(ex.getStatusCode()).body(body);
	}
}
