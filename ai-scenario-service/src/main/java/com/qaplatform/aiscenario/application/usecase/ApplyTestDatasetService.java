package com.qaplatform.aiscenario.application.usecase;

import com.qaplatform.aiscenario.application.command.ApplyTestDatasetCommand;
import com.qaplatform.aiscenario.domain.model.DiscoveredPage;
import com.qaplatform.aiscenario.domain.model.PageFeature;
import com.qaplatform.aiscenario.domain.model.StepInputValue;
import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.model.TestStep;
import com.qaplatform.aiscenario.domain.port.in.ApplyTestDatasetUseCase;
import com.qaplatform.aiscenario.domain.port.out.TestCampaignRepositoryPort;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

public class ApplyTestDatasetService implements ApplyTestDatasetUseCase {

    private final TestCampaignRepositoryPort campaignRepositoryPort;

    public ApplyTestDatasetService(TestCampaignRepositoryPort campaignRepositoryPort) {
        this.campaignRepositoryPort = campaignRepositoryPort;
    }

    @Override
    public TestScenario applyDataset(ApplyTestDatasetCommand command) {
        TestCampaign campaign = campaignRepositoryPort.findCampaignByScenarioId(command.scenarioId())
                .orElseThrow(() -> new NoSuchElementException("Scénario introuvable : " + command.scenarioId()));

        Map<Integer, String> updatesByOrder = command.stepInputs().stream()
                .collect(Collectors.toMap(
                        StepInputValue::stepOrder,
                        v -> v.inputData() != null ? v.inputData() : "",
                        (a, b) -> b));

        List<DiscoveredPage> updatedPages = campaign.pages().stream()
                .map(page -> new DiscoveredPage(
                        page.id(),
                        page.pageUrl(),
                        page.pageTitle(),
                        page.pagePath(),
                        page.features().stream()
                                .map(feature -> new PageFeature(
                                        feature.id(),
                                        feature.name(),
                                        feature.description(),
                                        feature.priority(),
                                        feature.scenarios().stream()
                                                .map(sc -> sc.id().equals(command.scenarioId())
                                                        ? updateScenarioSteps(sc, updatesByOrder)
                                                        : sc)
                                                .toList()))
                                .toList()))
                .toList();

        TestCampaign updatedCampaign = new TestCampaign(
                campaign.id(),
                campaign.projectId(),
                campaign.createdByUserId(),
                campaign.targetUrl(),
                campaign.aiProvider(),
                campaign.modelName(),
                campaign.usedPlatformFallbackKey(),
                campaign.preAuthEnabled(),
                campaign.preAuthLoginUrl(),
                campaign.securityLevel(),
                campaign.status(),
                campaign.errorMessage(),
                campaign.createdAt(),
                Instant.now(),
                updatedPages);

        TestCampaign saved = campaignRepositoryPort.save(updatedCampaign);
        return findScenario(saved, command.scenarioId());
    }

    private TestScenario updateScenarioSteps(TestScenario scenario, Map<Integer, String> updatesByOrder) {
        List<TestStep> updatedSteps = scenario.steps().stream()
                .map(step -> updatesByOrder.containsKey(step.stepOrder())
                        ? new TestStep(
                                step.id(),
                                step.stepOrder(),
                                step.actionType(),
                                step.locatorStrategy(),
                                step.locatorValue(),
                                updatesByOrder.get(step.stepOrder()),
                                step.expectedOutput())
                        : step)
                .toList();

        return new TestScenario(
                scenario.id(),
                scenario.code(),
                scenario.title(),
                scenario.description(),
                scenario.testType(),
                scenario.preconditions(),
                scenario.expectedResult(),
                scenario.scenarioKind(),
                scenario.securityLevel(),
                updatedSteps);
    }

    private TestScenario findScenario(TestCampaign campaign, UUID scenarioId) {
        return campaign.pages().stream()
                .flatMap(p -> p.features().stream())
                .flatMap(f -> f.scenarios().stream())
                .filter(s -> s.id().equals(scenarioId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Scénario introuvable : " + scenarioId));
    }
}
