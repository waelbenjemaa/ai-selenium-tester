package com.qaplatform.quotabilling.domain.model;

import java.math.BigDecimal;

public record ModelPricing(
        BigDecimal inputCostPer1M,
        BigDecimal outputCostPer1M) {}
