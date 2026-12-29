package com.qaplatform.seleniumrunner.application.usecase;

import com.qaplatform.seleniumrunner.application.dto.ExecutionStatusDto;
import com.qaplatform.seleniumrunner.domain.exception.ExecutionNotFoundException;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.port.in.GetExecutionStatusUseCase;
import com.qaplatform.seleniumrunner.domain.port.out.TestReportRepositoryPort;
import java.util.UUID;

public class GetExecutionStatusService implements GetExecutionStatusUseCase {

    private final TestReportRepositoryPort reportRepositoryPort;

    public GetExecutionStatusService(TestReportRepositoryPort reportRepositoryPort) {
        this.reportRepositoryPort = reportRepositoryPort;
    }

    @Override
    public ExecutionStatusDto getStatus(UUID executionRunId) {
        TestReport report = reportRepositoryPort.findByExecutionRunId(executionRunId)
                .orElseThrow(() -> new ExecutionNotFoundException(executionRunId));

        return new ExecutionStatusDto(
                report.executionRunId(),
                report.reportId(),
                report.runStatus(),
                report.browserType(),
                report.totalTests(),
                report.completedTests(),
                report.successCount(),
                report.failedCount(),
                report.errorCount(),
                report.passRatePercent(),
                report.totalDurationMs(),
                report.errorMessage(),
                report.startedAt(),
                report.generatedAt());
    }
}
