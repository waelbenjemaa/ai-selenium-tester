package com.qaplatform.seleniumrunner.domain.port.out;

import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import java.util.List;
import java.util.UUID;

public interface ScenarioCatalogClientPort {
    CatalogCampaign fetchCampaignScenarios(UUID campaignId, List<UUID> filterScenarioIds);

    record CatalogCampaign(String targetUrl, List<ScenarioToExecute> scenarios) {}
}
