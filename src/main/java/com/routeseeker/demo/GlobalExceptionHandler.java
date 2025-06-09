// src/main/java/com/routeseeker/demo/exception/GlobalExceptionHandler.java
package com.routeseeker.demo;

import com.routeseeker.demo.exceptions.UserNotFound;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Prinde toate excepțiile aruncate din controllere
 * și întoarce un JSON simplu ↴
 * {
 *   "timestamp": "2025-06-09T19:50:34Z",
 *   "status": 404,
 *   "error":  "User not found"
 * }
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    record ApiError(Instant timestamp, int status, String error) {
        ApiError(HttpStatus status, String error) {
            this(Instant.now(), status.value(), error);
        }
    }

    @ExceptionHandler(UserNotFound.class)
    public ResponseEntity<ApiError> handleUserNotFound(UserNotFound ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        Map<String,String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage));
        ApiError err = new ApiError(Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed");
        return ResponseEntity.badRequest().body(err);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> fallback(Exception ex) {
        ApiError err = new ApiError(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
    }
}
