package com.qaplatform.aiscenario.presentation.rest.request;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.PreAuthConfig;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

public record GenerateScenariosRequest(
        @NotNull UUID projectId,
        @NotBlank @Pattern(regexp = "^https?://.+") String targetUrl,
        @NotNull AiProvider aiProvider,
        String modelName,
        boolean usePlatformFallbackKey,
        String userApiKey,
        PreAuthConfig authConfig) {}
