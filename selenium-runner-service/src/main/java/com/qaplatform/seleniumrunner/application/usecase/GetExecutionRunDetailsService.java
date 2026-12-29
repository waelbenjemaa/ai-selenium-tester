package com.qaplatform.seleniumrunner.application.usecase;

import com.qaplatform.seleniumrunner.domain.model.ExecutionRun;
import com.qaplatform.seleniumrunner.domain.port.in.GetExecutionRunDetailsUseCase;
import com.qaplatform.seleniumrunner.domain.port.out.ExecutionRunRepositoryPort;
import java.util.Optional;
import java.util.UUID;

public class GetExecutionRunDetailsService implements GetExecutionRunDetailsUseCase {

    private final ExecutionRunRepositoryPort repositoryPort;

    public GetExecutionRunDetailsService(ExecutionRunRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Optional<ExecutionRun> getById(UUID executionRunId) {
        return repositoryPort.findById(executionRunId);
    }
}
