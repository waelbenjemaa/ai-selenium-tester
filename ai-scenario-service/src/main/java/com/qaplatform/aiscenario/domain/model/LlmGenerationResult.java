package com.qaplatform.aiscenario.domain.model;

import java.util.List;

public record LlmGenerationResult(
        List<DiscoveredPage> pages,
        long promptTokens,
        long completionTokens) {

    public long totalTokens() {
        return promptTokens + completionTokens;
    }
}
