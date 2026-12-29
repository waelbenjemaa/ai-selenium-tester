package com.qaplatform.aiscenario.domain.model;

import java.util.List;

public record GeneratedTestDataset(
        String datasetName,
        TestDataCategory category,
        String description,
        String expectedOutcome,
        List<StepInputValue> stepInputs) {}
