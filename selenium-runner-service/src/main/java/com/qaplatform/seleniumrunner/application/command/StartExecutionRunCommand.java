package com.qaplatform.seleniumrunner.application.command;

import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import java.util.List;
import java.util.UUID;

public record StartExecutionRunCommand(
        String userId,
        UUID projectId,
        UUID campaignId,
        List<UUID> scenarioIds,
        BrowserType browserType,
        boolean headless) {}
