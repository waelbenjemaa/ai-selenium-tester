package com.qaplatform.aiscenario.application.command;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import java.util.List;
import java.util.UUID;

public record GenerateRandomTestDataCommand(
        String userId,
        UUID projectId,
        UUID scenarioId,
        AiProvider aiProvider,
        String modelName,
        boolean usePlatformFallbackKey,
        String userApiKey,
        List<TestDataCategory> categories,
        int count) {}
