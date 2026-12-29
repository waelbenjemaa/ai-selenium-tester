package com.qaplatform.quotabilling.application.command;

import java.util.UUID;

public record RecordLlmUsageCommand(
        UUID reservationId,
        String userId,
        UUID projectId,
        UUID campaignId,
        String aiProvider,
        String modelName,
        long promptTokens,
        long completionTokens) {}
