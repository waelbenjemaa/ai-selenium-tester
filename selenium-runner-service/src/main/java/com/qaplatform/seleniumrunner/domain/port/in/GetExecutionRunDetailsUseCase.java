package com.qaplatform.seleniumrunner.domain.port.in;

import com.qaplatform.seleniumrunner.domain.model.ExecutionRun;
import java.util.Optional;
import java.util.UUID;

public interface GetExecutionRunDetailsUseCase {
    Optional<ExecutionRun> getById(UUID executionRunId);
}
