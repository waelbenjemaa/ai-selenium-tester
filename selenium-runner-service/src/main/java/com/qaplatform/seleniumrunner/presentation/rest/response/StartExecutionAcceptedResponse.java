package com.qaplatform.seleniumrunner.presentation.rest.response;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRunStatus;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import java.time.Instant;
import java.util.UUID;

public record StartExecutionAcceptedResponse(
        UUID executionRunId,
        UUID reportId,
        UUID campaignId,
        String targetUrl,
        BrowserType browserType,
        ExecutionRunStatus status,
        int totalTests,
        Instant startedAt) {

    public static StartExecutionAcceptedResponse fromDomain(TestReport report) {
        return new StartExecutionAcceptedResponse(
                report.executionRunId(),
                report.reportId(),
                report.campaignId(),
                report.targetUrl(),
                report.browserType(),
                report.runStatus(),
                report.totalTests(),
                report.startedAt());
    }
}
