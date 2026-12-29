package com.qaplatform.seleniumrunner.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record TestExecutionResult(
        UUID id,
        UUID scenarioId,
        String pageUrl,
        String pageTitle,
        String featureName,
        String scenarioCode,
        String scenarioTitle,
        TestStatus status,
        Map<String, String> inputs,
        String expectedOutput,
        String actualOutput,
        List<String> logs,
        String errorStacktrace,
        long durationMs,
        Instant executedAt,
        List<StepExecutionDetail> stepDetails) {}
