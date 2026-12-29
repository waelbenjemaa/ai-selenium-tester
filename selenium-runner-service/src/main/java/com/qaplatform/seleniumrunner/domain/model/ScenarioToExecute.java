package com.qaplatform.seleniumrunner.domain.model;

import java.util.List;
import java.util.UUID;

public record ScenarioToExecute(
        UUID scenarioId,
        String pageUrl,
        String pageTitle,
        String featureName,
        String scenarioCode,
        String scenarioTitle,
        String expectedResult,
        List<StepToExecute> steps) {

    public record StepToExecute(
            int stepOrder,
            String actionType,
            String locatorStrategy,
            String locatorValue,
            String inputData,
            String expectedOutput) {}
}
