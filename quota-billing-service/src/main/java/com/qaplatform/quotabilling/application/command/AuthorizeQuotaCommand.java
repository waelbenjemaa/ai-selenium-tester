package com.qaplatform.quotabilling.application.command;

import java.util.UUID;

public record AuthorizeQuotaCommand(
        String userId,
        UUID projectId,
        UUID campaignId,
        String aiProvider,
        String modelName,
        long estimatedTokens) {}
