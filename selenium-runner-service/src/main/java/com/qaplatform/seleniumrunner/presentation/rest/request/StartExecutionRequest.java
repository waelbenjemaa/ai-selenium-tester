package com.qaplatform.seleniumrunner.presentation.rest.request;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.PreAuthConfig;
import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record StartExecutionRequest(
        @NotNull UUID projectId,
        @NotNull UUID campaignId,
        String targetUrlOverride,
        List<UUID> selectedScenarioIds,
        List<ScenarioToExecute> inlineScenarios,
        @NotNull BrowserType browserType,
        boolean headless,
        PreAuthConfig authConfig,
        UUID paymentTransactionId) {}
