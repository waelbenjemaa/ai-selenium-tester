package com.qaplatform.aiscenario.application.usecase;

import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import com.qaplatform.aiscenario.domain.port.in.GetQuotaUsageUseCase;
import com.qaplatform.aiscenario.domain.port.out.QuotaPort;
import java.util.UUID;

public class GetQuotaUsageService implements GetQuotaUsageUseCase {

    private final QuotaPort quotaPort;

    public GetQuotaUsageService(QuotaPort quotaPort) {
        this.quotaPort = quotaPort;
    }

    @Override
    public QuotaUsage getCurrentUsage(String userId, UUID projectId) {
        return quotaPort.getOrInitCurrentQuota(userId, projectId);
    }
}
