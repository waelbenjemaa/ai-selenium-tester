package com.qaplatform.aiscenario.application.usecase;

import com.qaplatform.aiscenario.application.command.GenerateRandomTestDataCommand;
import com.qaplatform.aiscenario.application.dto.GeneratedTestDataOutcomeDto;
import com.qaplatform.aiscenario.domain.exception.QuotaExceededDomainException;
import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.AiProviderConfig;
import com.qaplatform.aiscenario.domain.model.KeySource;
import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import com.qaplatform.aiscenario.domain.model.RandomTestDataResult;
import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.port.in.GenerateRandomTestDataUseCase;
import com.qaplatform.aiscenario.domain.port.out.ApiKeyResolverPort;
import com.qaplatform.aiscenario.domain.port.out.LlmClientPort;
import com.qaplatform.aiscenario.domain.port.out.QuotaPort;
import com.qaplatform.aiscenario.domain.port.out.TestCampaignRepositoryPort;
import com.qaplatform.aiscenario.domain.service.TokenCostDomainService;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class GenerateRandomTestDataService implements GenerateRandomTestDataUseCase {

    private final TestCampaignRepositoryPort campaignRepositoryPort;
    private final ApiKeyResolverPort apiKeyResolverPort;
    private final QuotaPort quotaPort;
    private final LlmClientPort llmClientPort;
    private final TokenCostDomainService tokenCostService;
    private final long estimatedTokensPerRandomData;

    public GenerateRandomTestDataService(
            TestCampaignRepositoryPort campaignRepositoryPort,
            ApiKeyResolverPort apiKeyResolverPort,
            QuotaPort quotaPort,
            LlmClientPort llmClientPort,
            TokenCostDomainService tokenCostService,
            long estimatedTokensPerRandomData) {
        this.campaignRepositoryPort = campaignRepositoryPort;
        this.apiKeyResolverPort = apiKeyResolverPort;
        this.quotaPort = quotaPort;
        this.llmClientPort = llmClientPort;
        this.tokenCostService = tokenCostService;
        this.estimatedTokensPerRandomData = estimatedTokensPerRandomData;
    }

    @Override
    public GeneratedTestDataOutcomeDto generateRandomData(GenerateRandomTestDataCommand command) {
        TestCampaign campaign = campaignRepositoryPort.findCampaignByScenarioId(command.scenarioId())
                .orElseThrow(() -> new NoSuchElementException("Scénario introuvable : " + command.scenarioId()));

        TestScenario targetScenario = findScenario(campaign, command.scenarioId());
        AiProvider provider = command.aiProvider() != null ? command.aiProvider() : campaign.aiProvider();
        String requestedModel = (command.modelName() != null && !command.modelName().isBlank())
                ? command.modelName()
                : campaign.modelName();
        String effectiveModel = llmClientPort.resolveEffectiveModel(provider, requestedModel);

        AiProviderConfig aiConfig = new AiProviderConfig(
                provider,
                effectiveModel,
                command.usePlatformFallbackKey(),
                command.userApiKey());

        ApiKeyResolverPort.ResolvedApiKey resolvedKey = apiKeyResolverPort.resolve(aiConfig);
        boolean usesFallback = resolvedKey.keySource() == KeySource.PLATFORM_FALLBACK;
        UUID projectId = command.projectId() != null ? command.projectId() : campaign.projectId();

        if (usesFallback) {
            QuotaUsage currentQuota = quotaPort.getOrInitCurrentQuota(command.userId(), projectId);
            if (!currentQuota.hasEnoughTokens(estimatedTokensPerRandomData)) {
                throw new QuotaExceededDomainException(
                        "Quota mensuel insuffisant pour générer des jeux de données IA. Restant : "
                                + currentQuota.remainingTokens() + " tokens.");
            }
        }

        List<TestDataCategory> categories = (command.categories() == null || command.categories().isEmpty())
                ? List.of(TestDataCategory.VALID, TestDataCategory.BOUNDARY, TestDataCategory.INVALID)
                : command.categories();
        int count = command.count() > 0 ? Math.min(command.count(), 6) : 3;

        RandomTestDataResult result = llmClientPort.generateTestDatasets(
                provider,
                effectiveModel,
                resolvedKey.apiKey(),
                targetScenario,
                categories,
                count);

        QuotaUsage updatedQuota = null;
        if (usesFallback) {
            BigDecimal costUsd = tokenCostService.computeCostUsd(
                    provider, effectiveModel, result.promptTokens(), result.completionTokens());
            updatedQuota = quotaPort.recordUsageAndDecrement(
                    command.userId(),
                    projectId,
                    campaign.id(),
                    provider,
                    effectiveModel,
                    result.promptTokens(),
                    result.completionTokens(),
                    costUsd);
        }

        return new GeneratedTestDataOutcomeDto(targetScenario.id(), result.datasets(), updatedQuota);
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
