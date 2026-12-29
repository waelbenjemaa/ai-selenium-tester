package com.qaplatform.aiscenario.presentation.rest.request;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.PreAuthConfig;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

public record GenerateSecurityScenariosRequest(
        @NotNull UUID projectId,
        UUID existingCampaignId,
        @NotBlank @Pattern(regexp = "^https?://.+") String targetUrl,
        @NotNull AiProvider aiProvider,
        String modelName,
        boolean usePlatformFallbackKey,
        String userApiKey,
        @NotNull SecurityRequirementLevel securityLevel,
        PreAuthConfig authConfig) {}
