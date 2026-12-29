package com.qaplatform.seleniumrunner.application.dto;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRunStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ExecutionStatusDto(
        UUID executionRunId,
        UUID reportId,
        ExecutionRunStatus status,
        BrowserType browserType,
        int totalTests,
        int completedTests,
        int successCount,
        int failedCount,
        int errorCount,
        BigDecimal passRatePercent,
        long totalDurationMs,
        String errorMessage,
        Instant startedAt,
        Instant generatedAt) {}
