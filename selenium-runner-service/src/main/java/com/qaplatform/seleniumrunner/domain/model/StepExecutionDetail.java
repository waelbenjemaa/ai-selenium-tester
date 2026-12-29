package com.qaplatform.seleniumrunner.domain.model;

import java.time.Instant;
import java.util.UUID;

public record StepExecutionDetail(
        UUID id,
        int stepOrder,
        String actionType,
        String locatorStrategy,
        String locatorValue,
        String inputData,
        String expectedOutput,
        String outputObtained,
        TestStatus status,
        String logMessage,
        long durationMs,
        Instant executedAt) {}
