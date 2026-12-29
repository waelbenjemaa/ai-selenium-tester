package com.qaplatform.aiscenario.presentation.rest.response;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CampaignStatus;
import com.qaplatform.aiscenario.domain.model.DiscoveredPage;
import com.qaplatform.aiscenario.domain.model.KeySource;
import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import com.qaplatform.aiscenario.domain.model.TestCampaign;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CampaignScenariosResponse(
        UUID campaignId,
        UUID projectId,
        String targetUrl,
        CampaignStatus status,
        AiProvider aiProvider,
        String modelName,
        String keySourceUsed,
        boolean usedPlatformFallbackKey,
        String errorMessage,
        Instant createdAt,
        QuotaUsageResponse quotaUsage,
        List<DiscoveredPage> pages) {

    public static CampaignScenariosResponse fromDomain(TestCampaign campaign, QuotaUsage quota) {
        return new CampaignScenariosResponse(
                campaign.id(),
                campaign.projectId(),
                campaign.targetUrl(),
                campaign.status(),
                campaign.aiProvider(),
                campaign.modelName(),
                campaign.usedPlatformFallbackKey()
                        ? KeySource.PLATFORM_FALLBACK.name()
                        : KeySource.USER_PROVIDED.name(),
                campaign.usedPlatformFallbackKey(),
                campaign.errorMessage(),
                campaign.createdAt(),
                quota != null ? QuotaUsageResponse.fromDomain(quota) : null,
                campaign.pages());
    }
}
