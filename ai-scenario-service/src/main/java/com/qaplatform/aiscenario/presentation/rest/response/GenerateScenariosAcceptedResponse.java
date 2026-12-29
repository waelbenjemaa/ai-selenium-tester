package com.qaplatform.aiscenario.presentation.rest.response;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CampaignStatus;
import java.time.Instant;
import java.util.UUID;

public record GenerateScenariosAcceptedResponse(
        UUID campaignId,
        UUID projectId,
        String targetUrl,
        AiProvider aiProvider,
        String modelName,
        String keySourceUsed,
        CampaignStatus status,
        Instant createdAt) {}
