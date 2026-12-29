package com.qaplatform.seleniumrunner.presentation.rest.advice;

import com.qaplatform.seleniumrunner.domain.exception.ExecutionNotFoundException;
import com.qaplatform.seleniumrunner.domain.exception.PaymentRequiredException;
import com.qaplatform.seleniumrunner.domain.exception.ScenarioCatalogException;
import com.qaplatform.seleniumrunner.domain.exception.WebDriverExecutionException;
import com.qaplatform.seleniumrunner.presentation.rest.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PaymentRequiredException.class)
    public ResponseEntity<ApiErrorResponse> handlePaymentRequired(
            PaymentRequiredException ex, HttpServletRequest request) {
        return build(HttpStatus.PAYMENT_REQUIRED, "PAYMENT_REQUIRED", ex.getMessage(), request);
    }

    @ExceptionHandler(ExecutionNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ExecutionNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "EXECUTION_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(ScenarioCatalogException.class)
    public ResponseEntity<ApiErrorResponse> handleCatalogError(
            ScenarioCatalogException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "SCENARIO_CATALOG_ERROR", ex.getMessage(), request);
    }

    @ExceptionHandler(WebDriverExecutionException.class)
    public ResponseEntity<ApiErrorResponse> handleWebDriverError(
            WebDriverExecutionException ex, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "WEBDRIVER_ERROR", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Requête d'exécution invalide.", request);
    }

    private ResponseEntity<ApiErrorResponse> build(
            HttpStatus status, String code, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(
                new ApiErrorResponse(Instant.now(), status.value(), code, message, request.getRequestURI()));
    }
}
