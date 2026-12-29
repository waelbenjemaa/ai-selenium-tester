package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.TestCampaignEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataTestCampaignRepository extends JpaRepository<TestCampaignEntity, UUID> {
    List<TestCampaignEntity> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    @Query("SELECT DISTINCT c FROM TestCampaignEntity c "
            + "JOIN c.pages p JOIN p.features f JOIN f.scenarios s "
            + "WHERE s.id = :scenarioId")
    Optional<TestCampaignEntity> findByScenarioId(@Param("scenarioId") UUID scenarioId);
}
