package com.qaplatform.aiscenario.domain.port.in;

import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import java.util.UUID;

public interface GetQuotaUsageUseCase {
    QuotaUsage getCurrentUsage(String userId, UUID projectId);
}
