package com.qaplatform.quotabilling.domain.port.in;

import com.qaplatform.quotabilling.application.dto.QuotaUsageSummaryDto;
import com.qaplatform.quotabilling.application.query.GetQuotaUsageQuery;

public interface GetQuotaUsageSummaryUseCase {
    QuotaUsageSummaryDto getSummary(GetQuotaUsageQuery query);
}
