package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.TestCampaign;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestCampaignRepositoryPort {
    TestCampaign save(TestCampaign campaign);
    Optional<TestCampaign> findById(UUID campaignId);
    List<TestCampaign> findByProjectId(UUID projectId);
    Optional<TestCampaign> findCampaignByScenarioId(UUID scenarioId);
}
