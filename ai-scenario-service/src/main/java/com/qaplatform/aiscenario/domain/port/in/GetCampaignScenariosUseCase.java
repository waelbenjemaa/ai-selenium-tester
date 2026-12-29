package com.qaplatform.aiscenario.domain.port.in;

import com.qaplatform.aiscenario.domain.model.TestCampaign;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetCampaignScenariosUseCase {
    Optional<TestCampaign> getByCampaignId(UUID campaignId);
    List<TestCampaign> getByProjectId(UUID projectId);
}
