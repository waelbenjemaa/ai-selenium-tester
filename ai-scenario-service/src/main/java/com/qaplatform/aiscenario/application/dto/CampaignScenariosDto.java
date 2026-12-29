package com.qaplatform.aiscenario.application.dto;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CampaignStatus;
import com.qaplatform.aiscenario.domain.model.DiscoveredPage;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CampaignScenariosDto(
        UUID campaignId,
        UUID projectId,
        String targetUrl,
        CampaignStatus status,
        AiProvider aiProvider,
        String modelName,
        boolean usedPlatformFallbackKey,
        String errorMessage,
        Instant createdAt,
        List<DiscoveredPage> pages) {}
