package com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.entity.LlmUsageLedgerEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataLlmUsageLedgerRepository extends JpaRepository<LlmUsageLedgerEntity, UUID> {
    List<LlmUsageLedgerEntity> findByUserIdAndProjectIdAndBillingPeriod(
            String userId, UUID projectId, String billingPeriod);
}
