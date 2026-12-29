package com.qaplatform.aiscenario.infrastructure.config;

import com.qaplatform.aiscenario.application.usecase.ApplyTestDatasetService;
import com.qaplatform.aiscenario.application.usecase.AuthenticateUserService;
import com.qaplatform.aiscenario.application.usecase.BillingAndPaymentService;
import com.qaplatform.aiscenario.application.usecase.GenerateRandomTestDataService;
import com.qaplatform.aiscenario.application.usecase.GenerateSecurityScenariosService;
import com.qaplatform.aiscenario.application.usecase.GenerateTestScenariosService;
import com.qaplatform.aiscenario.application.usecase.GetCampaignScenariosService;
import com.qaplatform.aiscenario.application.usecase.GetQuotaUsageService;
import com.qaplatform.aiscenario.domain.port.in.ApplyTestDatasetUseCase;
import com.qaplatform.aiscenario.domain.port.in.AuthenticateUserUseCase;
import com.qaplatform.aiscenario.domain.port.in.BillingAndPaymentUseCase;
import com.qaplatform.aiscenario.domain.port.in.GenerateRandomTestDataUseCase;
import com.qaplatform.aiscenario.domain.port.in.GenerateSecurityScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.in.GenerateTestScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.in.GetCampaignScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.in.GetQuotaUsageUseCase;
import com.qaplatform.aiscenario.domain.port.out.ApiKeyResolverPort;
import com.qaplatform.aiscenario.domain.port.out.GoogleTokenVerifierPort;
import com.qaplatform.aiscenario.domain.port.out.LlmClientPort;
import com.qaplatform.aiscenario.domain.port.out.PasswordHasherPort;
import com.qaplatform.aiscenario.domain.port.out.PaymentTransactionRepositoryPort;
import com.qaplatform.aiscenario.domain.port.out.QuotaPort;
import com.qaplatform.aiscenario.domain.port.out.TestCampaignRepositoryPort;
import com.qaplatform.aiscenario.domain.port.out.UserRepositoryPort;
import com.qaplatform.aiscenario.domain.port.out.WebCrawlerPort;
import com.qaplatform.aiscenario.domain.service.CurrencyConversionDomainService;
import com.qaplatform.aiscenario.domain.service.ScenarioOrganizationDomainService;
import com.qaplatform.aiscenario.domain.service.TokenCostDomainService;
import com.qaplatform.aiscenario.infrastructure.adapter.out.crawler.CrawlerProperties;
import com.qaplatform.aiscenario.infrastructure.adapter.out.llm.LlmProviderProperties;
import com.qaplatform.aiscenario.infrastructure.adapter.out.security.BillingProperties;
import com.qaplatform.aiscenario.infrastructure.adapter.out.security.PlatformFallbackKeyProperties;
import com.qaplatform.aiscenario.infrastructure.adapter.out.security.SecretCryptoProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties({
        PlatformFallbackKeyProperties.class,
        LlmProviderProperties.class,
        CrawlerProperties.class,
        BillingProperties.class, SecretCryptoProperties.class})
public class AiScenarioBeanConfig {

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public ScenarioOrganizationDomainService scenarioOrganizationDomainService() {
        return new ScenarioOrganizationDomainService();
    }

    @Bean
    public TokenCostDomainService tokenCostDomainService() {
        return new TokenCostDomainService();
    }

    @Bean
    public CurrencyConversionDomainService currencyConversionDomainService() {
        return new CurrencyConversionDomainService();
    }

    @Bean
    public GenerateTestScenariosUseCase generateTestScenariosUseCase(
            ApiKeyResolverPort apiKeyResolverPort, QuotaPort quotaPort, WebCrawlerPort webCrawlerPort,
            LlmClientPort llmClientPort, TestCampaignRepositoryPort campaignRepositoryPort,
            ScenarioOrganizationDomainService organizationService, TokenCostDomainService tokenCostService,
            CrawlerProperties crawlerProperties,
            @Value("${platform.quota.estimated-tokens-per-generation:12000}") long estimatedTokens) {
        return new GenerateTestScenariosService(
                apiKeyResolverPort, quotaPort, webCrawlerPort, llmClientPort, campaignRepositoryPort,
                organizationService, tokenCostService, estimatedTokens, crawlerProperties.effectiveMaxPages());
    }

    @Bean
    public GenerateSecurityScenariosUseCase generateSecurityScenariosUseCase(
            ApiKeyResolverPort apiKeyResolverPort, QuotaPort quotaPort, WebCrawlerPort webCrawlerPort,
            LlmClientPort llmClientPort, TestCampaignRepositoryPort campaignRepositoryPort,
            ScenarioOrganizationDomainService organizationService, TokenCostDomainService tokenCostService,
            @Value("${platform.quota.estimated-tokens-per-generation:12000}") long estimatedTokens) {
        return new GenerateSecurityScenariosService(
                apiKeyResolverPort, quotaPort, webCrawlerPort, llmClientPort,
                campaignRepositoryPort, organizationService, tokenCostService, estimatedTokens);
    }

    @Bean
    public GenerateRandomTestDataUseCase generateRandomTestDataUseCase(
            TestCampaignRepositoryPort campaignRepositoryPort, ApiKeyResolverPort apiKeyResolverPort,
            QuotaPort quotaPort, LlmClientPort llmClientPort, TokenCostDomainService tokenCostService,
            @Value("${platform.quota.estimated-tokens-per-random-data:3000}") long estimatedTokensRandomData) {
        return new GenerateRandomTestDataService(
                campaignRepositoryPort, apiKeyResolverPort, quotaPort,
                llmClientPort, tokenCostService, estimatedTokensRandomData);
    }

    @Bean
    public ApplyTestDatasetUseCase applyTestDatasetUseCase(TestCampaignRepositoryPort campaignRepositoryPort) {
        return new ApplyTestDatasetService(campaignRepositoryPort);
    }

    @Bean
    public GetCampaignScenariosUseCase getCampaignScenariosUseCase(TestCampaignRepositoryPort repositoryPort) {
        return new GetCampaignScenariosService(repositoryPort);
    }

    @Bean
    public GetQuotaUsageUseCase getQuotaUsageUseCase(QuotaPort quotaPort) {
        return new GetQuotaUsageService(quotaPort);
    }

    @Bean
    public AuthenticateUserUseCase authenticateUserUseCase(
            UserRepositoryPort userRepositoryPort, PasswordHasherPort passwordHasherPort,
            GoogleTokenVerifierPort googleTokenVerifierPort) {
        return new AuthenticateUserService(userRepositoryPort, passwordHasherPort, googleTokenVerifierPort);
    }

    @Bean
    public BillingAndPaymentUseCase billingAndPaymentUseCase(
            CurrencyConversionDomainService conversionService, TokenCostDomainService tokenCostService,
            PaymentTransactionRepositoryPort paymentRepositoryPort, TestCampaignRepositoryPort campaignRepositoryPort,
            LlmClientPort llmClientPort, BillingProperties billingProperties,
            @Value("${platform.quota.estimated-tokens-per-generation:12000}") long estimatedTokens) {
        return new BillingAndPaymentService(
                conversionService, tokenCostService, paymentRepositoryPort, campaignRepositoryPort, llmClientPort,
                billingProperties.paymentBypassEnabled(), billingProperties.effectivePricePerStepEur(),
                billingProperties.effectiveDefaultSteps(), estimatedTokens, billingProperties.googleClientId());
    }
}
