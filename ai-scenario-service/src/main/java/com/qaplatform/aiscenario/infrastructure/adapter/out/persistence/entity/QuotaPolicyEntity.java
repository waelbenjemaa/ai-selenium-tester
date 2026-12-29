package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "quota_policies")
public class QuotaPolicyEntity {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "monthly_token_limit", nullable = false)
    private long monthlyTokenLimit;

    @Column(name = "remaining_tokens", nullable = false)
    private long remainingTokens;

    @Column(name = "billing_period", nullable = false, length = 7)
    private String billingPeriod;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public QuotaPolicyEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public long getMonthlyTokenLimit() { return monthlyTokenLimit; }
    public void setMonthlyTokenLimit(long monthlyTokenLimit) { this.monthlyTokenLimit = monthlyTokenLimit; }
    public long getRemainingTokens() { return remainingTokens; }
    public void setRemainingTokens(long remainingTokens) { this.remainingTokens = remainingTokens; }
    public String getBillingPeriod() { return billingPeriod; }
    public void setBillingPeriod(String billingPeriod) { this.billingPeriod = billingPeriod; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
