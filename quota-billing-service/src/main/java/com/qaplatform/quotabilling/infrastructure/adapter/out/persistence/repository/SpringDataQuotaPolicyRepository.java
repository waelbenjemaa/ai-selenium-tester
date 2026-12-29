package com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.entity.QuotaPolicyEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataQuotaPolicyRepository extends JpaRepository<QuotaPolicyEntity, UUID> {
    Optional<QuotaPolicyEntity> findFirstByProjectIdAndAiProviderAndActiveTrue(UUID projectId, String aiProvider);
    Optional<QuotaPolicyEntity> findFirstByUserIdAndAiProviderAndActiveTrue(String userId, String aiProvider);
}
