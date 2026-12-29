package com.qaplatform.seleniumrunner.application.usecase;

import com.qaplatform.seleniumrunner.domain.exception.ExecutionNotFoundException;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.port.in.GetTestReportUseCase;
import com.qaplatform.seleniumrunner.domain.port.out.TestReportRepositoryPort;
import java.util.List;
import java.util.UUID;

public class GetTestReportService implements GetTestReportUseCase {

    private final TestReportRepositoryPort reportRepositoryPort;

    public GetTestReportService(TestReportRepositoryPort reportRepositoryPort) {
        this.reportRepositoryPort = reportRepositoryPort;
    }

    @Override
    public TestReport getReportByExecutionRunId(UUID executionRunId) {
        return reportRepositoryPort.findByExecutionRunId(executionRunId)
                .orElseThrow(() -> new ExecutionNotFoundException(executionRunId));
    }

    @Override
    public List<TestReport> getReportsByProjectId(UUID projectId) {
        return reportRepositoryPort.findByProjectId(projectId);
    }
}
