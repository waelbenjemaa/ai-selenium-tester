package com.qaplatform.seleniumrunner.domain.model;

import java.time.Instant;
import java.util.UUID;

public record StepExecutionLog(
        UUID id,
        int stepOrder,
        String actionType,
        String targetLocator,
        String inputValue,
        String outputObtained,
        TestStatus status,
        String logMessage,
        long durationMs,
        Instant executedAt) {}
