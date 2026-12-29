package com.qaplatform.seleniumrunner.presentation.rest.response;

import java.time.Instant;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String errorCode,
        String message,
        String path) {}
