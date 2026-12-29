package com.qaplatform.aiscenario.domain.service;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.BillingCurrency;
import com.qaplatform.aiscenario.domain.model.BillingQuote;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class CurrencyConversionDomainService {

    private static final BigDecimal USD_PER_EUR = new BigDecimal("1.08");

    public BillingQuote computeQuote(
            int stepCount,
            boolean usePlatformFallbackKey,
            SecurityRequirementLevel securityLevel,
            AiProvider provider,
            String modelName,
            long estimatedTokens,
            BillingCurrency currency,
            BigDecimal pricePerStepEur,
            boolean paymentBypassEnabled,
            TokenCostDomainService tokenCostService) {

        int safeSteps = Math.max(0, stepCount);
        BigDecimal stepsCostEur = pricePerStepEur
                .multiply(BigDecimal.valueOf(safeSteps))
                .setScale(4, RoundingMode.HALF_UP);

        BigDecimal aiTokenCostEur = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        if (usePlatformFallbackKey && provider != null) {
            long promptTokens = Math.round(estimatedTokens * 0.45);
            long completionTokens = Math.max(0L, estimatedTokens - promptTokens);
            BigDecimal usdCost = tokenCostService.computeCostUsd(provider, modelName, promptTokens, completionTokens);
            aiTokenCostEur = usdCost
                    .divide(USD_PER_EUR, 4, RoundingMode.HALF_UP)
                    .add(new BigDecimal("0.0500"));
        }

        BigDecimal securitySurchargeEur = securityLevel != null
                ? securityLevel.surchargeEur()
                : BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);

        BigDecimal totalEur = stepsCostEur
                .add(aiTokenCostEur)
                .add(securitySurchargeEur)
                .setScale(4, RoundingMode.HALF_UP);
        BigDecimal rate = currency.rateFromEur();
        int scale = currency.scale();

        BigDecimal unitConverted = pricePerStepEur.multiply(rate).setScale(scale, RoundingMode.HALF_UP);
        BigDecimal stepsConverted = stepsCostEur.multiply(rate).setScale(scale, RoundingMode.HALF_UP);
        BigDecimal aiConverted = aiTokenCostEur.multiply(rate).setScale(scale, RoundingMode.HALF_UP);
        BigDecimal secConverted = securitySurchargeEur.multiply(rate).setScale(scale, RoundingMode.HALF_UP);
        BigDecimal totalConverted = totalEur.multiply(rate).setScale(scale, RoundingMode.HALF_UP);

        String details = safeSteps + " step(s) × " + unitConverted + " " + currency.symbol()
                + (usePlatformFallbackKey ? " + IA (" + aiConverted + " " + currency.symbol() + ")" : "")
                + (securityLevel != null
                ? " + Sécurité N" + securityLevel.levelNumber() + " (" + secConverted + " " + currency.symbol() + ")"
                : "");

        return new BillingQuote(
                safeSteps,
                usePlatformFallbackKey,
                securityLevel,
                currency,
                rate,
                pricePerStepEur,
                unitConverted,
                stepsCostEur,
                stepsConverted,
                aiTokenCostEur,
                aiConverted,
                securitySurchargeEur,
                secConverted,
                totalEur,
                totalConverted,
                paymentBypassEnabled,
                details);
    }
}
