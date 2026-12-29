package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.PreAuthConfig;
import java.util.List;

public interface WebCrawlerPort {
    List<CrawledPageContent> crawlApplication(String targetUrl, int maxPages, PreAuthConfig authConfig);

    default List<CrawledPageContent> crawlApplication(String targetUrl, int maxPages) {
        return crawlApplication(targetUrl, maxPages, PreAuthConfig.disabled());
    }
}
