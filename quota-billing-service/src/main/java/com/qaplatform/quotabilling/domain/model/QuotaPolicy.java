package com.qaplatform.quotabilling.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record QuotaPolicy(
        UUID id,
        String scopeType,
        String userId,
        UUID projectId,
        String aiProvider,
        long monthlyTokenLimit,
        BigDecimal monthlyBudgetUsd,
        boolean active) {

    public static QuotaPolicy defaultPlatformPolicy(UUID projectId) {
        return new QuotaPolicy(
                null,
                "PROJECT",
                null,
                projectId,
                "ALL",
                250_000L,
                new BigDecimal("15.0000"),
                true);
    }
}
