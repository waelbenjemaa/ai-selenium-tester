package com.qaplatform.seleniumrunner.infrastructure.adapter.out.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import com.qaplatform.seleniumrunner.domain.port.out.ScenarioCatalogClientPort;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ScenarioServiceRestClientAdapter implements ScenarioCatalogClientPort {

    private final RestClient restClient;

    public ScenarioServiceRestClientAdapter(
            RestClient.Builder builder,
            @Value("${platform.clients.scenario-service-base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public CatalogCampaign fetchCampaignScenarios(UUID campaignId, List<UUID> filterScenarioIds) {
        JsonNode root = restClient.get()
                .uri("/api/v1/scenarios/campaigns/{campaignId}", campaignId)
                .retrieve()
                .body(JsonNode.class);

        if (root == null) {
            throw new IllegalStateException("Campagne introuvable : " + campaignId);
        }

        String targetUrl = root.path("targetUrl").asText("");
        Set<UUID> filter = (filterScenarioIds == null || filterScenarioIds.isEmpty())
                ? Set.of()
                : new HashSet<>(filterScenarioIds);

        List<ScenarioToExecute> scenarios = new ArrayList<>();
        for (JsonNode page : root.path("pages")) {
            String pageUrl = page.path("pageUrl").asText("");
            String pageTitle = page.path("pageTitle").asText("");
            for (JsonNode feature : page.path("features")) {
                String featureName = feature.path("name").asText("");
                for (JsonNode sc : feature.path("scenarios")) {
                    UUID scId = UUID.fromString(sc.path("id").asText());
                    if (!filter.isEmpty() && !filter.contains(scId)) {
                        continue;
                    }
                    List<ScenarioToExecute.StepToExecute> steps = new ArrayList<>();
                    for (JsonNode st : sc.path("steps")) {
                        steps.add(new ScenarioToExecute.StepToExecute(
                                st.path("stepOrder").asInt(),
                                st.path("actionType").asText(),
                                st.path("locatorStrategy").asText(),
                                st.path("locatorValue").asText(),
                                st.path("inputData").asText(),
                                st.path("expectedOutput").asText()));
                    }
                    scenarios.add(new ScenarioToExecute(
                            scId,
                            pageUrl,
                            pageTitle,
                            featureName,
                            sc.path("code").asText(),
                            sc.path("title").asText(),
                            sc.path("expectedResult").asText(),
                            steps));
                }
            }
        }
        return new CatalogCampaign(targetUrl, scenarios);
    }
}
