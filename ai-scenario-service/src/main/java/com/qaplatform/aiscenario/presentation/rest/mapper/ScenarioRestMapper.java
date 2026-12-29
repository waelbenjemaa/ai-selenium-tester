package com.qaplatform.aiscenario.presentation.rest.mapper;

import com.qaplatform.aiscenario.application.command.GenerateScenariosCommand;
import com.qaplatform.aiscenario.application.command.GenerateSecurityScenariosCommand;
import com.qaplatform.aiscenario.application.dto.GeneratedCampaignResultDto;
import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.presentation.rest.request.GenerateScenariosRequest;
import com.qaplatform.aiscenario.presentation.rest.request.GenerateSecurityScenariosRequest;
import com.qaplatform.aiscenario.presentation.rest.response.CampaignScenariosResponse;
import org.springframework.stereotype.Component;

@Component
public class ScenarioRestMapper {

    public GenerateScenariosCommand toCommand(String userId, GenerateScenariosRequest request) {
        return new GenerateScenariosCommand(
                userId, request.projectId(), request.targetUrl(), request.aiProvider(),
                request.modelName(), request.usePlatformFallbackKey(), request.userApiKey(),
                request.authConfig());
    }

    public GenerateSecurityScenariosCommand toSecurityCommand(
            String userId, GenerateSecurityScenariosRequest request) {
        return new GenerateSecurityScenariosCommand(
                userId, request.projectId(), request.existingCampaignId(), request.targetUrl(),
                request.aiProvider(), request.modelName(), request.usePlatformFallbackKey(),
                request.userApiKey(), request.securityLevel(), request.authConfig());
    }

    public CampaignScenariosResponse toResponse(GeneratedCampaignResultDto dto) {
        return CampaignScenariosResponse.fromDomain(dto.campaign(), dto.quotaUsageAfterGeneration());
    }

    public CampaignScenariosResponse toResponse(TestCampaign campaign) {
        return CampaignScenariosResponse.fromDomain(campaign, null);
    }
}
