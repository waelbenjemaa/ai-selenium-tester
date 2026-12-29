package com.qaplatform.aiscenario.application.usecase;

import com.qaplatform.aiscenario.application.command.GenerateScenariosCommand;
import com.qaplatform.aiscenario.application.dto.GeneratedCampaignResultDto;
import com.qaplatform.aiscenario.domain.exception.InvalidAiConfigurationException;
import com.qaplatform.aiscenario.domain.exception.QuotaExceededDomainException;
import com.qaplatform.aiscenario.domain.model.AiProviderConfig;
import com.qaplatform.aiscenario.domain.model.CampaignStatus;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.DiscoveredPage;
import com.qaplatform.aiscenario.domain.model.KeySource;
import com.qaplatform.aiscenario.domain.model.LlmGenerationResult;
import com.qaplatform.aiscenario.domain.model.PreAuthConfig;
import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import com.qaplatform.aiscenario.domain.model.ScenarioKind;
import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.domain.port.in.GenerateTestScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.out.ApiKeyResolverPort;
import com.qaplatform.aiscenario.domain.port.out.LlmClientPort;
import com.qaplatform.aiscenario.domain.port.out.QuotaPort;
import com.qaplatform.aiscenario.domain.port.out.TestCampaignRepositoryPort;
import com.qaplatform.aiscenario.domain.port.out.WebCrawlerPort;
import com.qaplatform.aiscenario.domain.service.ScenarioOrganizationDomainService;
import com.qaplatform.aiscenario.domain.service.TokenCostDomainService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GenerateTestScenariosService implements GenerateTestScenariosUseCase {

    private final ApiKeyResolverPort apiKeyResolverPort;
    private final QuotaPort quotaPort;
    private final WebCrawlerPort webCrawlerPort;
    private final LlmClientPort llmClientPort;
    private final TestCampaignRepositoryPort campaignRepositoryPort;
    private final ScenarioOrganizationDomainService organizationService;
    private final TokenCostDomainService tokenCostService;
    private final long estimatedTokensPerGeneration;
    private final int maxCrawlPages;

    public GenerateTestScenariosService(
            ApiKeyResolverPort apiKeyResolverPort,
            QuotaPort quotaPort,
            WebCrawlerPort webCrawlerPort,
            LlmClientPort llmClientPort,
            TestCampaignRepositoryPort campaignRepositoryPort,
            ScenarioOrganizationDomainService organizationService,
            TokenCostDomainService tokenCostService,
            long estimatedTokensPerGeneration,
            int maxCrawlPages) {
        this.apiKeyResolverPort = apiKeyResolverPort;
        this.quotaPort = quotaPort;
        this.webCrawlerPort = webCrawlerPort;
        this.llmClientPort = llmClientPort;
        this.campaignRepositoryPort = campaignRepositoryPort;
        this.organizationService = organizationService;
        this.tokenCostService = tokenCostService;
        this.estimatedTokensPerGeneration = estimatedTokensPerGeneration;
        this.maxCrawlPages = maxCrawlPages;
    }

    @Override
    public GeneratedCampaignResultDto generate(GenerateScenariosCommand command) {
        if (command.aiProvider() == null) {
            throw new InvalidAiConfigurationException("Le fournisseur IA est obligatoire.");
        }

        String effectiveModel = llmClientPort.resolveEffectiveModel(command.aiProvider(), command.modelName());
        AiProviderConfig aiConfig = new AiProviderConfig(
                command.aiProvider(),
                effectiveModel,
                command.usePlatformFallbackKey(),
                command.userApiKey());

        ApiKeyResolverPort.ResolvedApiKey resolvedKey = apiKeyResolverPort.resolve(aiConfig);
        boolean usesFallback = resolvedKey.keySource() == KeySource.PLATFORM_FALLBACK;

        if (usesFallback) {
            QuotaUsage currentQuota = quotaPort.getOrInitCurrentQuota(command.userId(), command.projectId());
            if (!currentQuota.hasEnoughTokens(estimatedTokensPerGeneration)) {
                throw new QuotaExceededDomainException(
                        "Quota mensuel insuffisant pour la clé API de secours. Restant : "
                                + currentQuota.remainingTokens() + " tokens.");
            }
        }

        PreAuthConfig authConfig = command.authConfig() != null
                ? command.authConfig()
                : PreAuthConfig.disabled();

        TestCampaign campaign = campaignRepositoryPort.save(new TestCampaign(
                UUID.randomUUID(),
                command.projectId(),
                command.userId(),
                command.targetUrl(),
                aiConfig.provider(),
                aiConfig.modelName(),
                usesFallback,
                authConfig.enabled(),
                authConfig.enabled() ? authConfig.loginUrl() : null,
                null,
                CampaignStatus.GENERATING,
                null,
                Instant.now(),
                Instant.now(),
                List.of()));

        try {
            List<CrawledPageContent> crawledPages = webCrawlerPort.crawlApplication(
                    command.targetUrl(), maxCrawlPages, authConfig);

            List<DiscoveredPage> rawAccumulated = new ArrayList<>();
            long totalPromptTokens = 0L;
            long totalCompletionTokens = 0L;

            int passLimit = Math.min(crawledPages.size(), 4);
            if (passLimit <= 1) {
                LlmGenerationResult res = llmClientPort.generateOrganizedScenarios(
                        aiConfig.provider(), aiConfig.modelName(), resolvedKey.apiKey(),
                        command.targetUrl(), crawledPages);
                rawAccumulated.addAll(res.pages());
                totalPromptTokens += res.promptTokens();
                totalCompletionTokens += res.completionTokens();
            } else {
                for (int i = 0; i < passLimit; i++) {
                    CrawledPageContent singlePage = crawledPages.get(i);
                    LlmGenerationResult res = llmClientPort.generateOrganizedScenarios(
                            aiConfig.provider(), aiConfig.modelName(), resolvedKey.apiKey(),
                            singlePage.pageUrl(), List.of(singlePage));
                    rawAccumulated.addAll(res.pages());
                    totalPromptTokens += res.promptTokens();
                    totalCompletionTokens += res.completionTokens();
                }
            }

            List<DiscoveredPage> organizedPages = organizationService.normalizeAndOrganize(
                    rawAccumulated, ScenarioKind.FUNCTIONAL, null);
            TestCampaign savedReady = campaignRepositoryPort.save(campaign.markReady(organizedPages));

            QuotaUsage updatedQuota = null;
            if (usesFallback) {
                BigDecimal costUsd = tokenCostService.computeCostUsd(
                        aiConfig.provider(), aiConfig.modelName(), totalPromptTokens, totalCompletionTokens);
                updatedQuota = quotaPort.recordUsageAndDecrement(
                        command.userId(),
                        command.projectId(),
                        savedReady.id(),
                        aiConfig.provider(),
                        aiConfig.modelName(),
                        totalPromptTokens,
                        totalCompletionTokens,
                        costUsd);
            }
            return new GeneratedCampaignResultDto(savedReady, updatedQuota);
        } catch (Exception ex) {
            campaignRepositoryPort.save(campaign.markFailed(ex.getMessage()));
            throw ex;
        }
    }
}
