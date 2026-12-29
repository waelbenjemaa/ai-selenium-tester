package com.qaplatform.seleniumrunner.domain.port.out;

import com.qaplatform.seleniumrunner.domain.model.ExecutionRun;
import java.util.Optional;
import java.util.UUID;

public interface ExecutionRunRepositoryPort {
    ExecutionRun save(ExecutionRun run);
    Optional<ExecutionRun> findById(UUID executionRunId);
}
