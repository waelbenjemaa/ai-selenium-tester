package com.qaplatform.aiscenario.application.mapper;

import com.qaplatform.aiscenario.application.dto.CampaignScenariosDto;
import com.qaplatform.aiscenario.domain.model.TestCampaign;

public class CampaignApplicationMapper {
    public CampaignScenariosDto toDto(TestCampaign campaign) {
        return new CampaignScenariosDto(
                campaign.id(),
                campaign.projectId(),
                campaign.targetUrl(),
                campaign.status(),
                campaign.aiProvider(),
                campaign.modelName(),
                campaign.usedPlatformFallbackKey(),
                campaign.errorMessage(),
                campaign.createdAt(),
                campaign.pages()
        );
    }
}
