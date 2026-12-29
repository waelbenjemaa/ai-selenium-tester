package com.qaplatform.aiscenario.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record TestCampaign(
        UUID id,
        UUID projectId,
        String createdByUserId,
        String targetUrl,
        AiProvider aiProvider,
        String modelName,
        boolean usedPlatformFallbackKey,
        boolean preAuthEnabled,
        String preAuthLoginUrl,
        SecurityRequirementLevel securityLevel,
        CampaignStatus status,
        String errorMessage,
        Instant createdAt,
        Instant updatedAt,
        List<DiscoveredPage> pages) {

    public TestCampaign markReady(List<DiscoveredPage> organizedPages) {
        return new TestCampaign(
                id, projectId, createdByUserId, targetUrl, aiProvider, modelName,
                usedPlatformFallbackKey, preAuthEnabled, preAuthLoginUrl, securityLevel,
                CampaignStatus.READY, null, createdAt, Instant.now(), List.copyOf(organizedPages));
    }

    public TestCampaign markFailed(String reason) {
        return new TestCampaign(
                id, projectId, createdByUserId, targetUrl, aiProvider, modelName,
                usedPlatformFallbackKey, preAuthEnabled, preAuthLoginUrl, securityLevel,
                CampaignStatus.FAILED, reason, createdAt, Instant.now(), pages);
    }

    public TestCampaign withSecurityResults(SecurityRequirementLevel level, List<DiscoveredPage> securityPages) {
        List<DiscoveredPage> merged = new ArrayList<>(pages);
        merged.addAll(securityPages);
        return new TestCampaign(
                id, projectId, createdByUserId, targetUrl, aiProvider, modelName,
                usedPlatformFallbackKey, preAuthEnabled, preAuthLoginUrl, level,
                CampaignStatus.READY, null, createdAt, Instant.now(), List.copyOf(merged));
    }
}
