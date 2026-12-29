package com.qaplatform.aiscenario.application.command;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.PreAuthConfig;
import java.util.UUID;

public record GenerateScenariosCommand(
        String userId,
        UUID projectId,
        String targetUrl,
        AiProvider aiProvider,
        String modelName,
        boolean usePlatformFallbackKey,
        String userApiKey,
        PreAuthConfig authConfig) {}
