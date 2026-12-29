package com.qaplatform.aiscenario.application.command;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.PreAuthConfig;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import java.util.UUID;

public record GenerateSecurityScenariosCommand(
        String userId,
        UUID projectId,
        UUID existingCampaignId,
        String targetUrl,
        AiProvider aiProvider,
        String modelName,
        boolean usePlatformFallbackKey,
        String userApiKey,
        SecurityRequirementLevel securityLevel,
        PreAuthConfig authConfig) {}
