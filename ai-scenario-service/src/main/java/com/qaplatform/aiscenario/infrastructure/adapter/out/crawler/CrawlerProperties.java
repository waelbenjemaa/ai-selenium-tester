package com.qaplatform.aiscenario.infrastructure.adapter.out.crawler;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "platform.crawler")
public record CrawlerProperties(
        String seleniumRemoteUrl,
        int maxPages,
        int maxTabsPerPage,
        long pageLoadTimeoutSeconds) {

    public int effectiveMaxPages() {
        return maxPages > 0 ? maxPages : 10;
    }

    public int effectiveMaxTabs() {
        return maxTabsPerPage > 0 ? maxTabsPerPage : 15;
    }

    public long effectivePageLoadTimeout() {
        return pageLoadTimeoutSeconds > 0 ? pageLoadTimeoutSeconds : 20L;
    }
}
