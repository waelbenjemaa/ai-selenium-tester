package com.qaplatform.aiscenario.domain.exception;

public class PaymentRequiredDomainException extends RuntimeException {
    public PaymentRequiredDomainException(String message) {
        super(message);
    }
}
