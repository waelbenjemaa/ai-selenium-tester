package com.qaplatform.seleniumrunner.application.command;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.PreAuthConfig;
import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import java.util.List;
import java.util.UUID;

public record StartExecutionCommand(
        String userId,
        UUID projectId,
        UUID campaignId,
        String targetUrlOverride,
        List<UUID> selectedScenarioIds,
        List<ScenarioToExecute> inlineScenarios,
        BrowserType browserType,
        boolean headless,
        PreAuthConfig authConfig,
        UUID paymentTransactionId) {}
