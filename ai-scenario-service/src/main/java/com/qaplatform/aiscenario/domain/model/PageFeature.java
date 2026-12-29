package com.qaplatform.aiscenario.domain.model;

import java.util.List;
import java.util.UUID;

public record PageFeature(
        UUID id,
        String name,
        String description,
        String priority,
        List<TestScenario> scenarios) {}
