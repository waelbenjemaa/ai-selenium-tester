package com.qaplatform.quotabilling.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record QuotaUsageSummaryDto(
        String userId,
        UUID projectId,
        String billingPeriod,
        long monthlyTokenLimit,
        long consumedTokens,
        long reservedTokens,
        long remainingTokens,
        BigDecimal monthlyBudgetUsd,
        BigDecimal accumulatedCostUsd,
        List<ProviderBreakdown> usageByProvider) {

    public record ProviderBreakdown(
            String aiProvider,
            String modelName,
            long promptTokens,
            long completionTokens,
            BigDecimal costUsd) {}
}
