package com.qaplatform.seleniumrunner.domain.port.in;

import com.qaplatform.seleniumrunner.application.command.StartExecutionCommand;
import com.qaplatform.seleniumrunner.domain.model.TestReport;

public interface StartSeleniumExecutionUseCase {
    TestReport start(StartExecutionCommand command);
}
