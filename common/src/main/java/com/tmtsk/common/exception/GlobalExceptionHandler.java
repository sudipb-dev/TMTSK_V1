package com.tmtsk.common.exception;

import com.tmtsk.common.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global Exception Handler for all microservices (WebFlux compatible)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public Mono<ResponseEntity<ApiResponse<?>>> handleResourceNotFoundException(
            ResourceNotFoundException ex, ServerWebExchange exchange) {
        log.warn("Resource not found: {}", ex.getMessage());
        String path = exchange.getRequest().getURI().getPath();
        ApiResponse<?> response = ApiResponse.error(
                ex.getErrorCode(),
                ex.getMessage(),
                path
        );
        return Mono.just(new ResponseEntity<>(response, HttpStatus.NOT_FOUND));
    }

    @ExceptionHandler(BusinessException.class)
    public Mono<ResponseEntity<ApiResponse<?>>> handleBusinessException(
            BusinessException ex, ServerWebExchange exchange) {
        log.warn("Business error: {}", ex.getMessage());
        String path = exchange.getRequest().getURI().getPath();
        ApiResponse<?> response = ApiResponse.error(
                ex.getErrorCode(),
                ex.getMessage(),
                path
        );
        return Mono.just(new ResponseEntity<>(response, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(AuthenticationException.class)
    public Mono<ResponseEntity<ApiResponse<?>>> handleAuthenticationException(
            AuthenticationException ex, ServerWebExchange exchange) {
        log.warn("Authentication failed: {}", ex.getMessage());
        String path = exchange.getRequest().getURI().getPath();
        ApiResponse<?> response = ApiResponse.error(
                "AUTH_FAILED",
                "Authentication failed: " + ex.getMessage(),
                path
        );
        return Mono.just(new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public Mono<ResponseEntity<ApiResponse<?>>> handleBadCredentialsException(
            BadCredentialsException ex, ServerWebExchange exchange) {
        log.warn("Bad credentials provided");
        String path = exchange.getRequest().getURI().getPath();
        ApiResponse<?> response = ApiResponse.error(
                "BAD_CREDENTIALS",
                "Invalid username or password",
                path
        );
        return Mono.just(new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Mono<ResponseEntity<ApiResponse<?>>> handleValidationExceptions(
            MethodArgumentNotValidException ex, ServerWebExchange exchange) {
        log.warn("Validation failed for request");
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Object> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage("Validation failed");
        response.setErrorCode("VALIDATION_ERROR");
        response.setData(errors);
        response.setTimestamp(LocalDateTime.now());
        response.setPath(exchange.getRequest().getURI().getPath());

        return Mono.just(new ResponseEntity<>(response, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiResponse<?>>> handleGlobalException(
            Exception ex, ServerWebExchange exchange) {
        log.error("Unexpected error occurred", ex);
        String path = exchange.getRequest().getURI().getPath();
        ApiResponse<?> response = ApiResponse.error(
                "INTERNAL_ERROR",
                "An unexpected error occurred. Please try again later.",
                path
        );
        return Mono.just(new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR));
    }
}