package com.qaplatform.quotabilling.domain.port.in;

import com.qaplatform.quotabilling.application.command.RecordLlmUsageCommand;

public interface RecordLlmUsageUseCase {
    void record(RecordLlmUsageCommand command);
}
