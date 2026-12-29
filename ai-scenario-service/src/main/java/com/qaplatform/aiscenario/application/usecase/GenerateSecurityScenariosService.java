package com.qaplatform.aiscenario.application.usecase;

import com.qaplatform.aiscenario.application.command.GenerateSecurityScenariosCommand;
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
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.domain.port.in.GenerateSecurityScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.out.ApiKeyResolverPort;
import com.qaplatform.aiscenario.domain.port.out.LlmClientPort;
import com.qaplatform.aiscenario.domain.port.out.QuotaPort;
import com.qaplatform.aiscenario.domain.port.out.TestCampaignRepositoryPort;
import com.qaplatform.aiscenario.domain.port.out.WebCrawlerPort;
import com.qaplatform.aiscenario.domain.service.ScenarioOrganizationDomainService;
import com.qaplatform.aiscenario.domain.service.TokenCostDomainService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class GenerateSecurityScenariosService implements GenerateSecurityScenariosUseCase {

    private final ApiKeyResolverPort apiKeyResolverPort;
    private final QuotaPort quotaPort;
    private final WebCrawlerPort webCrawlerPort;
    private final LlmClientPort llmClientPort;
    private final TestCampaignRepositoryPort campaignRepositoryPort;
    private final ScenarioOrganizationDomainService organizationService;
    private final TokenCostDomainService tokenCostService;
    private final long estimatedTokensPerGeneration;

    public GenerateSecurityScenariosService(
            ApiKeyResolverPort apiKeyResolverPort,
            QuotaPort quotaPort,
            WebCrawlerPort webCrawlerPort,
            LlmClientPort llmClientPort,
            TestCampaignRepositoryPort campaignRepositoryPort,
            ScenarioOrganizationDomainService organizationService,
            TokenCostDomainService tokenCostService,
            long estimatedTokensPerGeneration) {
        this.apiKeyResolverPort = apiKeyResolverPort;
        this.quotaPort = quotaPort;
        this.webCrawlerPort = webCrawlerPort;
        this.llmClientPort = llmClientPort;
        this.campaignRepositoryPort = campaignRepositoryPort;
        this.organizationService = organizationService;
        this.tokenCostService = tokenCostService;
        this.estimatedTokensPerGeneration = estimatedTokensPerGeneration;
    }

    @Override
    public GeneratedCampaignResultDto generateSecurity(GenerateSecurityScenariosCommand command) {
        if (command.aiProvider() == null) {
            throw new InvalidAiConfigurationException("Le fournisseur IA est obligatoire.");
        }
        SecurityRequirementLevel level = command.securityLevel() != null
                ? command.securityLevel()
                : SecurityRequirementLevel.STANDARD;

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
                        "Quota mensuel insuffisant pour les tests de sécurité IA.");
            }
        }

        PreAuthConfig authConfig = command.authConfig() != null
                ? command.authConfig()
                : PreAuthConfig.disabled();

        TestCampaign baseCampaign = command.existingCampaignId() != null
                ? campaignRepositoryPort.findById(command.existingCampaignId()).orElse(null)
                : null;

        if (baseCampaign == null) {
            baseCampaign = campaignRepositoryPort.save(new TestCampaign(
                    UUID.randomUUID(),
                    command.projectId(),
                    command.userId(),
                    command.targetUrl(),
                    aiConfig.provider(),
                    aiConfig.modelName(),
                    usesFallback,
                    authConfig.enabled(),
                    authConfig.enabled() ? authConfig.loginUrl() : null,
                    level,
                    CampaignStatus.GENERATING,
                    null,
                    Instant.now(),
                    Instant.now(),
                    List.of()));
        }

        List<CrawledPageContent> crawledPages = webCrawlerPort.crawlApplication(
                command.targetUrl(), 5, authConfig);

        LlmGenerationResult llmResult = llmClientPort.generateSecurityScenarios(
                aiConfig.provider(),
                aiConfig.modelName(),
                resolvedKey.apiKey(),
                command.targetUrl(),
                level,
                crawledPages);

        List<DiscoveredPage> securityPages = organizationService.normalizeAndOrganize(
                llmResult.pages(), ScenarioKind.SECURITY, level);

        TestCampaign updated = campaignRepositoryPort.save(baseCampaign.withSecurityResults(level, securityPages));

        QuotaUsage updatedQuota = null;
        if (usesFallback) {
            BigDecimal costUsd = tokenCostService.computeCostUsd(
                    aiConfig.provider(), aiConfig.modelName(),
                    llmResult.promptTokens(), llmResult.completionTokens());
            updatedQuota = quotaPort.recordUsageAndDecrement(
                    command.userId(),
                    command.projectId(),
                    updated.id(),
                    aiConfig.provider(),
                    aiConfig.modelName(),
                    llmResult.promptTokens(),
                    llmResult.completionTokens(),
                    costUsd);
        }

        return new GeneratedCampaignResultDto(updated, updatedQuota);
    }
}
