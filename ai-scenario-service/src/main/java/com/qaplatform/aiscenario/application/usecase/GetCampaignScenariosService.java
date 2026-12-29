package com.qaplatform.aiscenario.application.usecase;

import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.domain.port.in.GetCampaignScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.out.TestCampaignRepositoryPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GetCampaignScenariosService implements GetCampaignScenariosUseCase {

    private final TestCampaignRepositoryPort repositoryPort;

    public GetCampaignScenariosService(TestCampaignRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Optional<TestCampaign> getByCampaignId(UUID campaignId) {
        return repositoryPort.findById(campaignId);
    }

    @Override
    public List<TestCampaign> getByProjectId(UUID projectId) {
        return repositoryPort.findByProjectId(projectId);
    }
}
