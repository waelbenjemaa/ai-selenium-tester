package com.qaplatform.quotabilling.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LlmUsageRecord(
        UUID id,
        UUID reservationId,
        String userId,
        UUID projectId,
        UUID campaignId,
        String aiProvider,
        String modelName,
        long promptTokens,
        long completionTokens,
        long totalTokens,
        BigDecimal unitCostInputPer1M,
        BigDecimal unitCostOutputPer1M,
        BigDecimal totalCostUsd,
        String billingPeriod,
        Instant recordedAt) {}
