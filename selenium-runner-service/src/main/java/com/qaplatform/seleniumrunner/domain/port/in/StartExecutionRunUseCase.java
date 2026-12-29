package com.qaplatform.seleniumrunner.domain.port.in;

import com.qaplatform.seleniumrunner.application.command.StartExecutionRunCommand;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRun;

public interface StartExecutionRunUseCase {
    ExecutionRun start(StartExecutionRunCommand command);
}
