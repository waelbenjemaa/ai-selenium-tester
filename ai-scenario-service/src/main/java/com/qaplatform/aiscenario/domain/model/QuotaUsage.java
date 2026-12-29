package com.qaplatform.aiscenario.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record QuotaUsage(
        String userId,
        UUID projectId,
        String billingPeriod,
        long monthlyTokenLimit,
        long consumedTokens,
        long remainingTokens,
        BigDecimal accumulatedCostUsd) {

    public boolean hasEnoughTokens(long requiredTokens) {
        return remainingTokens >= requiredTokens;
    }
}
