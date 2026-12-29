package com.qaplatform.seleniumrunner.domain.port.in;

import com.qaplatform.seleniumrunner.domain.model.TestReport;
import java.util.List;
import java.util.UUID;

public interface GetTestReportUseCase {
    TestReport getReportByExecutionRunId(UUID executionRunId);
    List<TestReport> getReportsByProjectId(UUID projectId);
}
