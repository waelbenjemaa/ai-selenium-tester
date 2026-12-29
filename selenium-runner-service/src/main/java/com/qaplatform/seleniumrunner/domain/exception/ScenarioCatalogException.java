package com.qaplatform.seleniumrunner.domain.exception;

public class ScenarioCatalogException extends RuntimeException {
    public ScenarioCatalogException(String message) {
        super(message);
    }

    public ScenarioCatalogException(String message, Throwable cause) {
        super(message, cause);
    }
}
