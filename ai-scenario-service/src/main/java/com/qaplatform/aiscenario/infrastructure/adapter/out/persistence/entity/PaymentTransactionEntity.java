package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_transactions")
public class PaymentTransactionEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "campaign_id")
    private UUID campaignId;

    @Column(name = "step_count", nullable = false)
    private int stepCount;

    @Column(name = "used_platform_fallback_key", nullable = false)
    private boolean usedPlatformFallbackKey;

    @Column(name = "steps_cost_eur", nullable = false, precision = 12, scale = 4)
    private BigDecimal stepsCostEur;

    @Column(name = "ai_token_cost_eur", nullable = false, precision = 12, scale = 4)
    private BigDecimal aiTokenCostEur;

    @Column(nullable = false, length = 8)
    private String currency;

    @Column(name = "exchange_rate", nullable = false, precision = 12, scale = 6)
    private BigDecimal exchangeRate;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 4)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String status;

    @Column(name = "card_last4", length = 4)
    private String cardLast4;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public PaymentTransactionEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getCampaignId() { return campaignId; }
    public void setCampaignId(UUID campaignId) { this.campaignId = campaignId; }
    public int getStepCount() { return stepCount; }
    public void setStepCount(int stepCount) { this.stepCount = stepCount; }
    public boolean isUsedPlatformFallbackKey() { return usedPlatformFallbackKey; }
    public void setUsedPlatformFallbackKey(boolean usedPlatformFallbackKey) { this.usedPlatformFallbackKey = usedPlatformFallbackKey; }
    public BigDecimal getStepsCostEur() { return stepsCostEur; }
    public void setStepsCostEur(BigDecimal stepsCostEur) { this.stepsCostEur = stepsCostEur; }
    public BigDecimal getAiTokenCostEur() { return aiTokenCostEur; }
    public void setAiTokenCostEur(BigDecimal aiTokenCostEur) { this.aiTokenCostEur = aiTokenCostEur; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getExchangeRate() { return exchangeRate; }
    public void setExchangeRate(BigDecimal exchangeRate) { this.exchangeRate = exchangeRate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
