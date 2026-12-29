package com.qaplatform.aiscenario.domain.model;

import java.util.List;

public record CrawledPageContent(
        String pageUrl,
        String pageTitle,
        String pagePath,
        List<String> interactiveElements,
        List<String> formFields,
        List<DiscoveredTab> tabs,
        List<String> buttons,
        List<DiscoveredForm> forms,
        List<String> links) {

    public record DiscoveredTab(
            String tabLabel,
            String locatorHint,
            List<String> revealedButtons,
            List<String> revealedFields) {}

    public record DiscoveredForm(
            String formSelector,
            String contextLabel,
            List<String> fields) {}
}
