package com.qaplatform.aiscenario.presentation.rest.request;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import java.util.List;
import java.util.UUID;

public record GenerateRandomTestDataRequest(
        UUID projectId,
        AiProvider aiProvider,
        String modelName,
        boolean usePlatformFallbackKey,
        String userApiKey,
        List<TestDataCategory> categories,
        Integer count) {}
