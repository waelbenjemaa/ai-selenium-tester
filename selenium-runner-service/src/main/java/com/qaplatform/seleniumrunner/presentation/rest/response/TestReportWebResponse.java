package com.qaplatform.seleniumrunner.presentation.rest.response;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRunStatus;
import com.qaplatform.seleniumrunner.domain.model.TestExecutionResult;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TestReportWebResponse(
        UUID reportId,
        UUID executionRunId,
        UUID projectId,
        UUID campaignId,
        String targetUrl,
        BrowserType browserType,
        ExecutionRunStatus status,
        KpiSummary kpis,
        Instant startedAt,
        Instant generatedAt,
        List<TestExecutionResult> results) {

    public record KpiSummary(
            int totalTests,
            int completedTests,
            int successCount,
            int failedCount,
            int errorCount,
            BigDecimal passRatePercent,
            long totalDurationMs) {}

    public static TestReportWebResponse fromDomain(TestReport report) {
        return new TestReportWebResponse(
                report.reportId(),
                report.executionRunId(),
                report.projectId(),
                report.campaignId(),
                report.targetUrl(),
                report.browserType(),
                report.runStatus(),
                new KpiSummary(
                        report.totalTests(),
                        report.completedTests(),
                        report.successCount(),
                        report.failedCount(),
                        report.errorCount(),
                        report.passRatePercent(),
                        report.totalDurationMs()),
                report.startedAt(),
                report.generatedAt(),
                report.results());
    }
}
