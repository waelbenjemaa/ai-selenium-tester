package com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "llm_usage_ledger")
public class LlmUsageLedgerEntity {

    @Id
    private UUID id;

    @Column(name = "reservation_id")
    private UUID reservationId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Column(name = "ai_provider", nullable = false)
    private String aiProvider;

    @Column(name = "model_name", nullable = false)
    private String modelName;

    @Column(name = "key_source", nullable = false)
    private String keySource;

    @Column(name = "prompt_tokens", nullable = false)
    private long promptTokens;

    @Column(name = "completion_tokens", nullable = false)
    private long completionTokens;

    @Column(name = "total_tokens", insertable = false, updatable = false)
    private long totalTokens;

    @Column(name = "unit_cost_input_per_1m", nullable = false, precision = 10, scale = 4)
    private BigDecimal unitCostInputPer1M;

    @Column(name = "unit_cost_output_per_1m", nullable = false, precision = 10, scale = 4)
    private BigDecimal unitCostOutputPer1M;

    @Column(name = "total_cost_usd", nullable = false, precision = 12, scale = 6)
    private BigDecimal totalCostUsd;

    @Column(name = "billing_period", nullable = false, length = 7)
    private String billingPeriod;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    public LlmUsageLedgerEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getReservationId() { return reservationId; }
    public void setReservationId(UUID reservationId) { this.reservationId = reservationId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getCampaignId() { return campaignId; }
    public void setCampaignId(UUID campaignId) { this.campaignId = campaignId; }
    public String getAiProvider() { return aiProvider; }
    public void setAiProvider(String aiProvider) { this.aiProvider = aiProvider; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getKeySource() { return keySource; }
    public void setKeySource(String keySource) { this.keySource = keySource; }
    public long getPromptTokens() { return promptTokens; }
    public void setPromptTokens(long promptTokens) { this.promptTokens = promptTokens; }
    public long getCompletionTokens() { return completionTokens; }
    public void setCompletionTokens(long completionTokens) { this.completionTokens = completionTokens; }
    public long getTotalTokens() { return totalTokens; }
    public void setTotalTokens(long totalTokens) { this.totalTokens = totalTokens; }
    public BigDecimal getUnitCostInputPer1M() { return unitCostInputPer1M; }
    public void setUnitCostInputPer1M(BigDecimal unitCostInputPer1M) { this.unitCostInputPer1M = unitCostInputPer1M; }
    public BigDecimal getUnitCostOutputPer1M() { return unitCostOutputPer1M; }
    public void setUnitCostOutputPer1M(BigDecimal unitCostOutputPer1M) { this.unitCostOutputPer1M = unitCostOutputPer1M; }
    public BigDecimal getTotalCostUsd() { return totalCostUsd; }
    public void setTotalCostUsd(BigDecimal totalCostUsd) { this.totalCostUsd = totalCostUsd; }
    public String getBillingPeriod() { return billingPeriod; }
    public void setBillingPeriod(String billingPeriod) { this.billingPeriod = billingPeriod; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
}
