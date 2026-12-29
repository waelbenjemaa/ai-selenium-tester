package com.qaplatform.seleniumrunner.domain.port.out;

import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import java.util.List;
import java.util.UUID;

public interface ScenarioCatalogPort {
    CatalogLoadResult loadCampaignScenarios(UUID campaignId, List<UUID> selectedScenarioIds);

    record CatalogLoadResult(String targetUrl, List<ScenarioToExecute> scenarios) {}
}
