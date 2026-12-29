package com.qaplatform.aiscenario.presentation.rest.response;

import com.qaplatform.aiscenario.application.dto.GeneratedTestDataOutcomeDto;
import com.qaplatform.aiscenario.domain.model.GeneratedTestDataset;
import java.util.List;
import java.util.UUID;

public record RandomTestDataResponse(
        UUID scenarioId,
        List<GeneratedTestDataset> datasets,
        QuotaUsageResponse quotaUsage) {

    public static RandomTestDataResponse fromDto(GeneratedTestDataOutcomeDto dto) {
        return new RandomTestDataResponse(
                dto.scenarioId(),
                dto.datasets(),
                dto.quotaUsage() != null ? QuotaUsageResponse.fromDomain(dto.quotaUsage()) : null);
    }
}
