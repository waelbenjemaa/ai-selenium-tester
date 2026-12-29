package com.qaplatform.seleniumrunner.domain.port.out;

import com.qaplatform.seleniumrunner.domain.model.ExecutionRun;

public interface ExecutionEventPublisherPort {
    void publishExecutionCompleted(ExecutionRun completedRun);
}
