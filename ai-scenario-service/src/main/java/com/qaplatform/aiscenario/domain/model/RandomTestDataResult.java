package com.qaplatform.aiscenario.domain.model;

import java.util.List;

public record RandomTestDataResult(
        List<GeneratedTestDataset> datasets,
        long promptTokens,
        long completionTokens) {}
