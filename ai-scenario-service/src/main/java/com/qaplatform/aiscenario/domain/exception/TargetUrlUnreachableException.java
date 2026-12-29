package com.qaplatform.aiscenario.domain.exception;

public class TargetUrlUnreachableException extends RuntimeException {
    public TargetUrlUnreachableException(String message, Throwable cause) {
        super(message, cause);
    }
}
