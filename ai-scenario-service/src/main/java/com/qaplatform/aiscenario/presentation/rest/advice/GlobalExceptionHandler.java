package com.qaplatform.aiscenario.presentation.rest.advice;

import com.qaplatform.aiscenario.domain.exception.AuthenticationDomainException;
import com.qaplatform.aiscenario.domain.exception.InvalidAiConfigurationException;
import com.qaplatform.aiscenario.domain.exception.LlmIntegrationException;
import com.qaplatform.aiscenario.domain.exception.PaymentRequiredDomainException;
import com.qaplatform.aiscenario.domain.exception.QuotaExceededDomainException;
import com.qaplatform.aiscenario.domain.exception.TargetUrlUnreachableException;
import com.qaplatform.aiscenario.presentation.rest.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationDomainException.class)
    public ResponseEntity<ApiErrorResponse> handleAuth(
            AuthenticationDomainException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, "AUTHENTICATION_FAILED", ex.getMessage(), request);
    }

    @ExceptionHandler(PaymentRequiredDomainException.class)
    public ResponseEntity<ApiErrorResponse> handlePaymentRequired(
            PaymentRequiredDomainException ex, HttpServletRequest request) {
        return build(HttpStatus.PAYMENT_REQUIRED, "PAYMENT_REQUIRED", ex.getMessage(), request);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            NoSuchElementException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request);
    }

    @ExceptionHandler(QuotaExceededDomainException.class)
    public ResponseEntity<ApiErrorResponse> handleQuotaExceeded(
            QuotaExceededDomainException ex, HttpServletRequest request) {
        return build(HttpStatus.TOO_MANY_REQUESTS, "PLATFORM_QUOTA_EXCEEDED", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidAiConfigurationException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidConfig(
            InvalidAiConfigurationException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "INVALID_AI_CONFIGURATION", ex.getMessage(), request);
    }

    @ExceptionHandler(TargetUrlUnreachableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreachableUrl(
            TargetUrlUnreachableException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_GATEWAY, "TARGET_URL_UNREACHABLE", ex.getMessage(), request);
    }

    @ExceptionHandler(LlmIntegrationException.class)
    public ResponseEntity<ApiErrorResponse> handleLlmError(
            LlmIntegrationException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_GATEWAY, "LLM_INTEGRATION_ERROR", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Paramètres de requête invalides.", request);
    }

    private ResponseEntity<ApiErrorResponse> build(
            HttpStatus status, String code, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(
                new ApiErrorResponse(Instant.now(), status.value(), code, message, request.getRequestURI()));
    }
}
