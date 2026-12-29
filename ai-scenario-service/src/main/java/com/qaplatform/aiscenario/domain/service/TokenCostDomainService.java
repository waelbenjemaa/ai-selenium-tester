package com.qaplatform.aiscenario.domain.service;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class TokenCostDomainService {

    private static final BigDecimal ONE_MILLION = new BigDecimal("1000000");

    public BigDecimal computeCostUsd(
            AiProvider provider,
            String modelName,
            long promptTokens,
            long completionTokens) {
        String m = modelName == null ? "" : modelName.toLowerCase();
        BigDecimal inputPer1M;
        BigDecimal outputPer1M;

        if (provider == AiProvider.GEMINI) {
            if (m.contains("flash-lite")) {
                inputPer1M = new BigDecimal("0.10");
                outputPer1M = new BigDecimal("0.40");
            } else if (m.contains("3.8-flash") || m.contains("3.7-flash")) {
                inputPer1M = new BigDecimal("0.75");
                outputPer1M = new BigDecimal("3.75");
            } else if (m.contains("flash")) {
                inputPer1M = new BigDecimal("0.30");
                outputPer1M = new BigDecimal("1.50");
            } else {
                inputPer1M = new BigDecimal("1.25");
                outputPer1M = new BigDecimal("5.00");
            }
        } else if (provider == AiProvider.OPENAI) {
            if (m.contains("mini")) {
                inputPer1M = new BigDecimal("0.15");
                outputPer1M = new BigDecimal("0.60");
            } else {
                inputPer1M = new BigDecimal("2.50");
                outputPer1M = new BigDecimal("10.00");
            }
        } else {
            if (m.contains("haiku")) {
                inputPer1M = new BigDecimal("1.00");
                outputPer1M = new BigDecimal("5.00");
            } else {
                inputPer1M = new BigDecimal("3.00");
                outputPer1M = new BigDecimal("15.00");
            }
        }

        BigDecimal inCost = BigDecimal.valueOf(promptTokens)
                .multiply(inputPer1M)
                .divide(ONE_MILLION, 6, RoundingMode.HALF_UP);
        BigDecimal outCost = BigDecimal.valueOf(completionTokens)
                .multiply(outputPer1M)
                .divide(ONE_MILLION, 6, RoundingMode.HALF_UP);
        return inCost.add(outCost);
    }
}
