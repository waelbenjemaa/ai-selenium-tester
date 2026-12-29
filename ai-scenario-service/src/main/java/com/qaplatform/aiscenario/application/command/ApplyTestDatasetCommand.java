package com.qaplatform.aiscenario.application.command;

import com.qaplatform.aiscenario.domain.model.StepInputValue;
import java.util.List;
import java.util.UUID;

public record ApplyTestDatasetCommand(
        UUID scenarioId,
        List<StepInputValue> stepInputs) {}
