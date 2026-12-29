package com.qaplatform.quotabilling.domain.service;

import com.qaplatform.quotabilling.domain.model.ModelPricing;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class CostCalculationDomainService {

    private static final BigDecimal ONE_MILLION = new BigDecimal("1000000");

    public ModelPricing resolvePricing(String aiProvider, String modelName) {
        String normalized = modelName == null ? "" : modelName.toLowerCase();
        if (normalized.contains("gpt-4o-mini")) {
            return new ModelPricing(new BigDecimal("0.1500"), new BigDecimal("0.6000"));
        }
        if (normalized.contains("gpt-4o")) {
            return new ModelPricing(new BigDecimal("2.5000"), new BigDecimal("10.0000"));
        }
        if (normalized.contains("gemini-2.5-flash") || normalized.contains("gemini-2.0-flash")) {
            return new ModelPricing(new BigDecimal("0.1500"), new BigDecimal("0.6000"));
        }
        if (normalized.contains("gemini")) {
            return new ModelPricing(new BigDecimal("1.2500"), new BigDecimal("5.0000"));
        }
        if (normalized.contains("claude")) {
            return new ModelPricing(new BigDecimal("3.0000"), new BigDecimal("15.0000"));
        }
        return new ModelPricing(new BigDecimal("2.0000"), new BigDecimal("8.0000"));
    }

    public BigDecimal computeTotalCostUsd(long promptTokens, long completionTokens, ModelPricing pricing) {
        BigDecimal inputCost = BigDecimal.valueOf(promptTokens)
                .multiply(pricing.inputCostPer1M())
                .divide(ONE_MILLION, 6, RoundingMode.HALF_UP);
        BigDecimal outputCost = BigDecimal.valueOf(completionTokens)
                .multiply(pricing.outputCostPer1M())
                .divide(ONE_MILLION, 6, RoundingMode.HALF_UP);
        return inputCost.add(outputCost);
    }
}
