package com.qaplatform.seleniumrunner.domain.port.out;

import com.qaplatform.seleniumrunner.domain.model.TestReport;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestReportRepositoryPort {
    TestReport save(TestReport report);
    Optional<TestReport> findByExecutionRunId(UUID executionRunId);
    List<TestReport> findByProjectId(UUID projectId);
}
