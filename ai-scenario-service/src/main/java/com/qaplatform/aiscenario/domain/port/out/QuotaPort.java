package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import java.math.BigDecimal;
import java.util.UUID;

public interface QuotaPort {
    QuotaUsage getOrInitCurrentQuota(String userId, UUID projectId);

    QuotaUsage recordUsageAndDecrement(
            String userId,
            UUID projectId,
            UUID campaignId,
            AiProvider provider,
            String modelName,
            long promptTokens,
            long completionTokens,
            BigDecimal estimatedCostUsd);
}
