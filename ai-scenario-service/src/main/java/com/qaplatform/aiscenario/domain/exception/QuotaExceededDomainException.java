package com.qaplatform.aiscenario.domain.exception;

public class QuotaExceededDomainException extends RuntimeException {
    public QuotaExceededDomainException(String message) {
        super(message);
    }
}
