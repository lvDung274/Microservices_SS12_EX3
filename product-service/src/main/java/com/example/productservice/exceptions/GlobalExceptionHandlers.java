package com.example.productservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandlers {

    @ExceptionHandler(HttpNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(HttpNotFoundException e) {
        return response(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(HttpConflictException.class)
    public ResponseEntity<Map<String, String>> handleConflict(HttpConflictException e) {
        return response(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(LockBusyException.class)
    public ResponseEntity<Map<String, String>> handleBusy(LockBusyException e) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, e);
    }

    private ResponseEntity<Map<String, String>> response(HttpStatus status, RuntimeException e) {
        return ResponseEntity.status(status).body(Map.of("message", e.getMessage()));
    }
}
