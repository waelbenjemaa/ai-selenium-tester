package com.qaplatform.aiscenario.domain.model;

import java.math.BigDecimal;

public enum SecurityRequirementLevel {
    STANDARD(1, "Standard — Hygiène Web / OWASP Top 10 de base", new BigDecimal("2.0000")),
    ADVANCED(2, "Avancé — E-Commerce / SaaS B2B", new BigDecimal("5.0000")),
    CRITICAL(3, "Critique — Santé / Données Sensibles / RGPD", new BigDecimal("10.0000")),
    BANKING_INSURANCE(4, "Banque & Assurance — DORA / PCI-DSS / ISO 27001 / ASVS L3", new BigDecimal("20.0000"));

    private final int levelNumber;
    private final String label;
    private final BigDecimal surchargeEur;

    SecurityRequirementLevel(int levelNumber, String label, BigDecimal surchargeEur) {
        this.levelNumber = levelNumber;
        this.label = label;
        this.surchargeEur = surchargeEur;
    }

    public int levelNumber() { return levelNumber; }
    public String label() { return label; }
    public BigDecimal surchargeEur() { return surchargeEur; }
}
