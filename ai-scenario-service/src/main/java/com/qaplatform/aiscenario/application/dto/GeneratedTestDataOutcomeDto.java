package com.qaplatform.aiscenario.application.dto;

import com.qaplatform.aiscenario.domain.model.GeneratedTestDataset;
import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import java.util.List;
import java.util.UUID;

public record GeneratedTestDataOutcomeDto(
        UUID scenarioId,
        List<GeneratedTestDataset> datasets,
        QuotaUsage quotaUsage) {}
