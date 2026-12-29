package com.qaplatform.seleniumrunner.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ExecutionRun(
        UUID id,
        UUID projectId,
        UUID campaignId,
        String triggeredByUserId,
        String targetUrl,
        BrowserType browserType,
        boolean headless,
        ExecutionRunStatus status,
        int totalScenarios,
        int successCount,
        int failedCount,
        int errorCount,
        Instant startedAt,
        Instant finishedAt,
        Instant createdAt,
        List<ScenarioExecution> results) {

    public ExecutionRun completedWith(List<ScenarioExecution> executedResults) {
        int success = (int) executedResults.stream().filter(r -> r.status() == TestStatus.SUCCESS).count();
        int failed = (int) executedResults.stream().filter(r -> r.status() == TestStatus.FAILED).count();
        int error = (int) executedResults.stream().filter(r -> r.status() == TestStatus.ERROR).count();
        return new ExecutionRun(
                id, projectId, campaignId, triggeredByUserId, targetUrl,
                browserType, headless, ExecutionRunStatus.COMPLETED,
                executedResults.size(), success, failed, error,
                startedAt, Instant.now(), createdAt, executedResults);
    }
}
