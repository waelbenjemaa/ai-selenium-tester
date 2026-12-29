package com.qaplatform.aiscenario.application.dto;

import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import com.qaplatform.aiscenario.domain.model.TestCampaign;

public record GeneratedCampaignResultDto(
        TestCampaign campaign,
        QuotaUsage quotaUsageAfterGeneration) {}
