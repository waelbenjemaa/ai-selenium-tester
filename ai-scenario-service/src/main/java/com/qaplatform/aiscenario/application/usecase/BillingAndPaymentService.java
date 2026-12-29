package com.qaplatform.aiscenario.application.usecase;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.BillingCurrency;
import com.qaplatform.aiscenario.domain.model.BillingQuote;
import com.qaplatform.aiscenario.domain.model.PaymentStatus;
import com.qaplatform.aiscenario.domain.model.PaymentTransaction;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.domain.port.in.BillingAndPaymentUseCase;
import com.qaplatform.aiscenario.domain.port.out.LlmClientPort;
import com.qaplatform.aiscenario.domain.port.out.PaymentTransactionRepositoryPort;
import com.qaplatform.aiscenario.domain.port.out.TestCampaignRepositoryPort;
import com.qaplatform.aiscenario.domain.service.CurrencyConversionDomainService;
import com.qaplatform.aiscenario.domain.service.TokenCostDomainService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class BillingAndPaymentService implements BillingAndPaymentUseCase {

    private final CurrencyConversionDomainService conversionService;
    private final TokenCostDomainService tokenCostService;
    private final PaymentTransactionRepositoryPort paymentRepositoryPort;
    private final TestCampaignRepositoryPort campaignRepositoryPort;
    private final LlmClientPort llmClientPort;
    private final boolean paymentBypassEnabled;
    private final BigDecimal pricePerStepEur;
    private final int defaultEstimatedSteps;
    private final long estimatedTokensPerGeneration;
    private final String googleClientId;

    public BillingAndPaymentService(
            CurrencyConversionDomainService conversionService,
            TokenCostDomainService tokenCostService,
            PaymentTransactionRepositoryPort paymentRepositoryPort,
            TestCampaignRepositoryPort campaignRepositoryPort,
            LlmClientPort llmClientPort,
            boolean paymentBypassEnabled,
            BigDecimal pricePerStepEur,
            int defaultEstimatedSteps,
            long estimatedTokensPerGeneration,
            String googleClientId) {
        this.conversionService = conversionService;
        this.tokenCostService = tokenCostService;
        this.paymentRepositoryPort = paymentRepositoryPort;
        this.campaignRepositoryPort = campaignRepositoryPort;
        this.llmClientPort = llmClientPort;
        this.paymentBypassEnabled = paymentBypassEnabled;
        this.pricePerStepEur = pricePerStepEur;
        this.defaultEstimatedSteps = defaultEstimatedSteps;
        this.estimatedTokensPerGeneration = estimatedTokensPerGeneration;
        this.googleClientId = googleClientId == null ? "" : googleClientId.trim();
    }

    @Override
    public BillingConfigSnapshot getConfig() {
        return new BillingConfigSnapshot(
                paymentBypassEnabled,
                pricePerStepEur,
                defaultEstimatedSteps,
                !googleClientId.isBlank(),
                googleClientId);
    }

    @Override
    public BillingQuote calculateQuote(
            Integer requestedSteps,
            UUID campaignId,
            boolean usePlatformFallbackKey,
            SecurityRequirementLevel securityLevel,
            AiProvider aiProvider,
            String modelName,
            BillingCurrency currency) {
        int stepCount = resolveStepCount(requestedSteps, campaignId);
        AiProvider effectiveProvider = aiProvider != null ? aiProvider : AiProvider.GEMINI;
        String effectiveModel = llmClientPort.resolveEffectiveModel(effectiveProvider, modelName);
        BillingCurrency safeCurrency = currency != null ? currency : BillingCurrency.EUR;

        return conversionService.computeQuote(
                stepCount,
                usePlatformFallbackKey,
                securityLevel,
                effectiveProvider,
                effectiveModel,
                estimatedTokensPerGeneration,
                safeCurrency,
                pricePerStepEur,
                paymentBypassEnabled,
                tokenCostService);
    }

    @Override
    public PaymentTransaction processPayment(
            String userId,
            UUID projectId,
            UUID campaignId,
            Integer requestedSteps,
            boolean usePlatformFallbackKey,
            SecurityRequirementLevel securityLevel,
            AiProvider aiProvider,
            String modelName,
            BillingCurrency currency,
            String cardLast4) {
        BillingQuote quote = calculateQuote(
                requestedSteps, campaignId, usePlatformFallbackKey, securityLevel, aiProvider, modelName, currency);

        PaymentStatus status = paymentBypassEnabled ? PaymentStatus.BYPASSED_DEV : PaymentStatus.PAID;
        String safeLast4 = (cardLast4 != null && cardLast4.length() >= 4)
                ? cardLast4.substring(cardLast4.length() - 4)
                : "4242";

        PaymentTransaction tx = new PaymentTransaction(
                UUID.randomUUID(),
                userId,
                projectId,
                campaignId,
                quote.stepCount(),
                quote.usedPlatformFallbackKey(),
                quote.stepsCostEur(),
                quote.aiTokenCostEur(),
                quote.currency(),
                quote.exchangeRateFromEur(),
                quote.totalAmountConverted(),
                status,
                paymentBypassEnabled ? null : safeLast4,
                Instant.now());

        return paymentRepositoryPort.save(tx);
    }

    @Override
    public boolean verifyTransactionPaid(UUID transactionId) {
        if (paymentBypassEnabled) {
            return true;
        }
        if (transactionId == null) {
            return false;
        }
        return paymentRepositoryPort.findById(transactionId)
                .map(tx -> tx.status() == PaymentStatus.PAID)
                .orElse(false);
    }

    private int resolveStepCount(Integer requestedSteps, UUID campaignId) {
        if (requestedSteps != null && requestedSteps > 0) {
            return requestedSteps;
        }
        if (campaignId != null) {
            int actual = campaignRepositoryPort.findById(campaignId)
                    .map(this::countCampaignSteps)
                    .orElse(0);
            if (actual > 0) return actual;
        }
        return defaultEstimatedSteps;
    }

    private int countCampaignSteps(TestCampaign campaign) {
        return campaign.pages().stream()
                .flatMap(p -> p.features().stream())
                .flatMap(f -> f.scenarios().stream())
                .mapToInt(s -> s.steps().size())
                .sum();
    }
}
