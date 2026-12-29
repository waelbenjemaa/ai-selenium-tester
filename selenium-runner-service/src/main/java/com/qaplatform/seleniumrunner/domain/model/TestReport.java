package com.qaplatform.seleniumrunner.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TestReport(
        UUID reportId,
        UUID executionRunId,
        UUID projectId,
        UUID campaignId,
        String triggeredByUserId,
        String targetUrl,
        BrowserType browserType,
        boolean headless,
        ExecutionRunStatus runStatus,
        int totalTests,
        int completedTests,
        int successCount,
        int failedCount,
        int errorCount,
        BigDecimal passRatePercent,
        long totalDurationMs,
        String errorMessage,
        Instant startedAt,
        Instant generatedAt,
        List<TestExecutionResult> results) {

    public TestReport withProgress(List<TestExecutionResult> partialResults,
                                   int success,
                                   int failed,
                                   int error,
                                   BigDecimal passRate,
                                   long durationMs) {
        return new TestReport(
                reportId, executionRunId, projectId, campaignId, triggeredByUserId,
                targetUrl, browserType, headless, ExecutionRunStatus.RUNNING,
                totalTests, partialResults.size(), success, failed, error,
                passRate, durationMs, null, startedAt, null, List.copyOf(partialResults));
    }

    public TestReport completed(List<TestExecutionResult> finalResults,
                                int success,
                                int failed,
                                int error,
                                BigDecimal passRate,
                                long durationMs) {
        return new TestReport(
                reportId, executionRunId, projectId, campaignId, triggeredByUserId,
                targetUrl, browserType, headless, ExecutionRunStatus.COMPLETED,
                totalTests, finalResults.size(), success, failed, error,
                passRate, durationMs, null, startedAt, Instant.now(), List.copyOf(finalResults));
    }

    public TestReport failed(String reason, List<TestExecutionResult> partialResults) {
        return new TestReport(
                reportId, executionRunId, projectId, campaignId, triggeredByUserId,
                targetUrl, browserType, headless, ExecutionRunStatus.FAILED,
                totalTests, partialResults.size(), successCount, failedCount, errorCount,
                passRatePercent, totalDurationMs, reason, startedAt, Instant.now(), List.copyOf(partialResults));
    }
}
