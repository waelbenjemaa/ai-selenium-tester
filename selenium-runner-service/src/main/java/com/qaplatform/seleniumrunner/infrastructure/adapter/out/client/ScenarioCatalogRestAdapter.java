package com.qaplatform.seleniumrunner.infrastructure.adapter.out.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.qaplatform.seleniumrunner.domain.exception.ScenarioCatalogException;
import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import com.qaplatform.seleniumrunner.domain.port.out.ScenarioCatalogPort;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ScenarioCatalogRestAdapter implements ScenarioCatalogPort {

    private final RestClient restClient;

    public ScenarioCatalogRestAdapter(
            RestClient.Builder builder,
            @Value("${platform.clients.scenario-service-base-url}") String scenarioServiceUrl) {
        this.restClient = builder.baseUrl(scenarioServiceUrl).build();
    }

    @Override
    public CatalogLoadResult loadCampaignScenarios(UUID campaignId, List<UUID> selectedScenarioIds) {
        try {
            JsonNode root = restClient.get()
                    .uri("/api/v1/scenarios/campaigns/{campaignId}", campaignId)
                    .retrieve()
                    .body(JsonNode.class);

            if (root == null) {
                throw new ScenarioCatalogException("Campagne introuvable : " + campaignId);
            }

            String targetUrl = root.path("targetUrl").asText("");
            Set<UUID> filter = (selectedScenarioIds == null || selectedScenarioIds.isEmpty())
                    ? Set.of()
                    : new HashSet<>(selectedScenarioIds);

            List<ScenarioToExecute> scenarios = new ArrayList<>();
            for (JsonNode page : root.path("pages")) {
                String pageUrl = page.path("pageUrl").asText("");
                String pageTitle = page.path("pageTitle").asText("");
                for (JsonNode feature : page.path("features")) {
                    String featureName = feature.path("name").asText("");
                    for (JsonNode sc : feature.path("scenarios")) {
                        UUID scenarioId = UUID.fromString(sc.path("id").asText());
                        if (!filter.isEmpty() && !filter.contains(scenarioId)) {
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
                                scenarioId,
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
            return new CatalogLoadResult(targetUrl, scenarios);
        } catch (ScenarioCatalogException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ScenarioCatalogException(
                    "Erreur lors de la récupération des scénarios depuis ai-scenario-service : " + ex.getMessage(),
                    ex);
        }
    }
}
