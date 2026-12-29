package com.qaplatform.aiscenario.infrastructure.adapter.out.security;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "platform.billing")
public record BillingProperties(
        boolean paymentBypassEnabled,
        BigDecimal pricePerStepEur,
        int defaultEstimatedStepsPerCampaign,
        String googleClientId) {

    public BigDecimal effectivePricePerStepEur() {
        return pricePerStepEur != null ? pricePerStepEur : new BigDecimal("0.50");
    }

    public int effectiveDefaultSteps() {
        return defaultEstimatedStepsPerCampaign > 0 ? defaultEstimatedStepsPerCampaign : 20;
    }
}
