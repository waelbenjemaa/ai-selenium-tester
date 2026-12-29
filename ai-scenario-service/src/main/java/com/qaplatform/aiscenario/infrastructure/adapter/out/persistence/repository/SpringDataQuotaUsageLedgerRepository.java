package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.QuotaUsageLedgerEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataQuotaUsageLedgerRepository extends JpaRepository<QuotaUsageLedgerEntity, UUID> {
    List<QuotaUsageLedgerEntity> findByUserIdAndProjectIdAndBillingPeriod(
            String userId, UUID projectId, String billingPeriod);
}
