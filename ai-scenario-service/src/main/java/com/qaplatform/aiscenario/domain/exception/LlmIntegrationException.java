package com.qaplatform.aiscenario.domain.exception;

public class LlmIntegrationException extends RuntimeException {
    public LlmIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }

    public LlmIntegrationException(String message) {
        super(message);
    }
}
