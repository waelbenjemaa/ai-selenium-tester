package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence;

import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.domain.port.out.TestCampaignRepositoryPort;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.mapper.CampaignPersistenceMapper;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository.SpringDataTestCampaignRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TestCampaignPersistenceAdapter implements TestCampaignRepositoryPort {

    private final SpringDataTestCampaignRepository repository;
    private final CampaignPersistenceMapper mapper;

    public TestCampaignPersistenceAdapter(
            SpringDataTestCampaignRepository repository,
            CampaignPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public TestCampaign save(TestCampaign campaign) {
        return mapper.toDomain(repository.save(mapper.toEntity(campaign)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TestCampaign> findById(UUID campaignId) {
        return repository.findById(campaignId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TestCampaign> findByProjectId(UUID projectId) {
        return repository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TestCampaign> findCampaignByScenarioId(UUID scenarioId) {
        return repository.findByScenarioId(scenarioId).map(mapper::toDomain);
    }
}
