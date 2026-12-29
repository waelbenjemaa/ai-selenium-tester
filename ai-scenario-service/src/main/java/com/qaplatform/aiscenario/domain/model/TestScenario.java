package com.qaplatform.aiscenario.domain.model;

import java.util.List;
import java.util.UUID;

public record TestScenario(
        UUID id,
        String code,
        String title,
        String description,
        String testType,
        String preconditions,
        String expectedResult,
        ScenarioKind scenarioKind,
        SecurityRequirementLevel securityLevel,
        List<TestStep> steps) {}
