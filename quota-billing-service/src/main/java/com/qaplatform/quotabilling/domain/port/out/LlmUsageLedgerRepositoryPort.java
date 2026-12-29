package com.qaplatform.quotabilling.domain.port.out;

import com.qaplatform.quotabilling.domain.model.LlmUsageRecord;
import java.util.List;
import java.util.UUID;

public interface LlmUsageLedgerRepositoryPort {
    LlmUsageRecord save(LlmUsageRecord record);
    List<LlmUsageRecord> findByUserProjectAndPeriod(String userId, UUID projectId, String billingPeriod);
}
