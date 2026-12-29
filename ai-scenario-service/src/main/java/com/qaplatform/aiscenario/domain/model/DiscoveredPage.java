package com.qaplatform.aiscenario.domain.model;

import java.util.List;
import java.util.UUID;

public record DiscoveredPage(
        UUID id,
        String pageUrl,
        String pageTitle,
        String pagePath,
        List<PageFeature> features) {}
