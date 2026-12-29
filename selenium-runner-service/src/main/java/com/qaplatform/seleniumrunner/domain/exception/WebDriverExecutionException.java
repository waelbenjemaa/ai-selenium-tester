package com.qaplatform.seleniumrunner.domain.exception;

public class WebDriverExecutionException extends RuntimeException {
    public WebDriverExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
