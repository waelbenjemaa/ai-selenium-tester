package com.qaplatform.aiscenario.domain.model;

import java.util.UUID;

public record TestStep(
        UUID id,
        int stepOrder,
        String actionType,
        String locatorStrategy,
        String locatorValue,
        String inputData,
        String expectedOutput) {}
