package com.qaplatform.quotabilling.domain.port.out;

import com.qaplatform.quotabilling.domain.model.QuotaPolicy;
import java.util.Optional;
import java.util.UUID;

public interface QuotaPolicyRepositoryPort {
    Optional<QuotaPolicy> findEffectivePolicy(String userId, UUID projectId, String aiProvider);
}
