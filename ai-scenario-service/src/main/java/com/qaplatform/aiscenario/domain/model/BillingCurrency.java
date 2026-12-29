package com.qaplatform.aiscenario.domain.model;

import java.math.BigDecimal;

public enum BillingCurrency {
    EUR("€", new BigDecimal("1.000000"), 2),
    USD("$", new BigDecimal("1.080000"), 2),
    GBP("£", new BigDecimal("0.850000"), 2),
    CHF("CHF", new BigDecimal("0.950000"), 2),
    CAD("CA$", new BigDecimal("1.500000"), 2),
    TND("DT", new BigDecimal("3.380000"), 3),
    MAD("DH", new BigDecimal("10.800000"), 2);

    private final String symbol;
    private final BigDecimal rateFromEur;
    private final int scale;

    BillingCurrency(String symbol, BigDecimal rateFromEur, int scale) {
        this.symbol = symbol;
        this.rateFromEur = rateFromEur;
        this.scale = scale;
    }

    public String symbol() { return symbol; }
    public BigDecimal rateFromEur() { return rateFromEur; }
    public int scale() { return scale; }
}
