package com.qaplatform.aiscenario.presentation.rest.response;

import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import java.math.BigDecimal;
import java.util.UUID;

public record QuotaUsageResponse(
        String userId,
        UUID projectId,
        String billingPeriod,
        long monthlyTokenLimit,
        long consumedTokens,
        long remainingTokens,
        BigDecimal accumulatedCostUsd) {

    public static QuotaUsageResponse fromDomain(QuotaUsage quota) {
        return new QuotaUsageResponse(
                quota.userId(),
                quota.projectId(),
                quota.billingPeriod(),
                quota.monthlyTokenLimit(),
                quota.consumedTokens(),
                quota.remainingTokens(),
                quota.accumulatedCostUsd());
    }
}
