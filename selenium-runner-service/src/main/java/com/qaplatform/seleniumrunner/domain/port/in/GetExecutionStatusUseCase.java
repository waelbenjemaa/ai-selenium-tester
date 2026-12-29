package com.qaplatform.seleniumrunner.domain.port.in;

import com.qaplatform.seleniumrunner.application.dto.ExecutionStatusDto;
import java.util.UUID;

public interface GetExecutionStatusUseCase {
    ExecutionStatusDto getStatus(UUID executionRunId);
}
