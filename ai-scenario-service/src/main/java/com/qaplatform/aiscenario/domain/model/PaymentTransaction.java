package com.qaplatform.aiscenario.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentTransaction(
        UUID id,
        String userId,
        UUID projectId,
        UUID campaignId,
        int stepCount,
        boolean usedPlatformFallbackKey,
        BigDecimal stepsCostEur,
        BigDecimal aiTokenCostEur,
        BillingCurrency currency,
        BigDecimal exchangeRate,
        BigDecimal totalAmount,
        PaymentStatus status,
        String cardLast4,
        Instant createdAt) {}
