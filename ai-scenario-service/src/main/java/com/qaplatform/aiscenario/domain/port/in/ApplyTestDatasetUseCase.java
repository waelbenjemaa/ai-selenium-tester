package com.qaplatform.aiscenario.domain.port.in;

import com.qaplatform.aiscenario.application.command.ApplyTestDatasetCommand;
import com.qaplatform.aiscenario.domain.model.TestScenario;

public interface ApplyTestDatasetUseCase {
    TestScenario applyDataset(ApplyTestDatasetCommand command);
}
