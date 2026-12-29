package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "test_campaigns")
public class TestCampaignEntity {

    @Id
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "created_by_user_id", nullable = false)
    private String createdByUserId;

    @Column(name = "target_url", nullable = false, length = 2048)
    private String targetUrl;

    @Column(name = "ai_provider", nullable = false)
    private String aiProvider;

    @Column(name = "model_name", nullable = false)
    private String modelName;

    @Column(name = "used_platform_fallback_key", nullable = false)
    private boolean usedPlatformFallbackKey;

    @Column(name = "pre_auth_enabled", nullable = false)
    private boolean preAuthEnabled;

    @Column(name = "pre_auth_login_url", length = 2048)
    private String preAuthLoginUrl;

    @Column(name = "security_level")
    private String securityLevel;

    @Column(nullable = false)
    private String status;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DiscoveredPageEntity> pages = new ArrayList<>();

    public TestCampaignEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public String getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(String createdByUserId) { this.createdByUserId = createdByUserId; }
    public String getTargetUrl() { return targetUrl; }
    public void setTargetUrl(String targetUrl) { this.targetUrl = targetUrl; }
    public String getAiProvider() { return aiProvider; }
    public void setAiProvider(String aiProvider) { this.aiProvider = aiProvider; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public boolean isUsedPlatformFallbackKey() { return usedPlatformFallbackKey; }
    public void setUsedPlatformFallbackKey(boolean usedPlatformFallbackKey) { this.usedPlatformFallbackKey = usedPlatformFallbackKey; }
    public boolean isPreAuthEnabled() { return preAuthEnabled; }
    public void setPreAuthEnabled(boolean preAuthEnabled) { this.preAuthEnabled = preAuthEnabled; }
    public String getPreAuthLoginUrl() { return preAuthLoginUrl; }
    public void setPreAuthLoginUrl(String preAuthLoginUrl) { this.preAuthLoginUrl = preAuthLoginUrl; }
    public String getSecurityLevel() { return securityLevel; }
    public void setSecurityLevel(String securityLevel) { this.securityLevel = securityLevel; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public List<DiscoveredPageEntity> getPages() { return pages; }
    public void setPages(List<DiscoveredPageEntity> pages) { this.pages = pages; }
}
