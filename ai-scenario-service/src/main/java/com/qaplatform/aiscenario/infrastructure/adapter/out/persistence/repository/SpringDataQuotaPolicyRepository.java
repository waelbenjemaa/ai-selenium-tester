package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.QuotaPolicyEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataQuotaPolicyRepository extends JpaRepository<QuotaPolicyEntity, UUID> {
    Optional<QuotaPolicyEntity> findByUserIdAndProjectIdAndBillingPeriod(
            String userId, UUID projectId, String billingPeriod);
}
