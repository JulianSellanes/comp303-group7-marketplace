/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (<student number>), Josefina Sellanes (<student number>),
 * Alice Huynh (<student number>), Adrian Myers (301214610)
 * Submission date: 2026-12-14
 */

package com.group7.marketplace.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(annotations = org.springframework.web.bind.annotation.RestController.class)
public class GlobalExceptionHandler {
    @ExceptionHandler(WebExchangeBindException.class)
    // Converts request validation errors into the documented JSON response.
    public ResponseEntity<Map<String,Object>> validation(WebExchangeBindException ex) {
        Map<String,String> errors=new LinkedHashMap<>();
        ex.getFieldErrors().forEach(e->errors.putIfAbsent(e.getField(),e.getDefaultMessage()));
        Map<String,Object> body=new LinkedHashMap<>(); body.put("status",400); body.put("message","Validation failed."); body.put("errors",errors);
        return ResponseEntity.badRequest().body(body);
    }
    @ExceptionHandler(ResponseStatusException.class)
    // Converts service status exceptions into JSON with their HTTP status.
    public ResponseEntity<Map<String,Object>> status(ResponseStatusException ex) {
        Map<String,Object> body=new LinkedHashMap<>(); body.put("status",ex.getStatusCode().value()); body.put("message",ex.getReason()==null?"Request failed.":ex.getReason());
        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }
}

