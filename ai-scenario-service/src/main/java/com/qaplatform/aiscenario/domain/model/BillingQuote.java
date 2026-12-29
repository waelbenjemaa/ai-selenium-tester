package com.qaplatform.aiscenario.domain.model;

import java.math.BigDecimal;

public record BillingQuote(
        int stepCount,
        boolean usedPlatformFallbackKey,
        SecurityRequirementLevel securityLevel,
        BillingCurrency currency,
        BigDecimal exchangeRateFromEur,
        BigDecimal unitPricePerStepEur,
        BigDecimal unitPricePerStepConverted,
        BigDecimal stepsCostEur,
        BigDecimal stepsCostConverted,
        BigDecimal aiTokenCostEur,
        BigDecimal aiTokenCostConverted,
        BigDecimal securitySurchargeEur,
        BigDecimal securitySurchargeConverted,
        BigDecimal totalAmountEur,
        BigDecimal totalAmountConverted,
        boolean paymentBypassEnabled,
        String calculationDetails) {}
