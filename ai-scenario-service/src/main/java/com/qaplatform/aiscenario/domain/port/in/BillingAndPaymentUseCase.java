package com.qaplatform.aiscenario.domain.port.in;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.BillingCurrency;
import com.qaplatform.aiscenario.domain.model.BillingQuote;
import com.qaplatform.aiscenario.domain.model.PaymentTransaction;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import java.math.BigDecimal;
import java.util.UUID;

public interface BillingAndPaymentUseCase {
    BillingConfigSnapshot getConfig();

    BillingQuote calculateQuote(
            Integer requestedSteps,
            UUID campaignId,
            boolean usePlatformFallbackKey,
            SecurityRequirementLevel securityLevel,
            AiProvider aiProvider,
            String modelName,
            BillingCurrency currency);

    PaymentTransaction processPayment(
            String userId,
            UUID projectId,
            UUID campaignId,
            Integer requestedSteps,
            boolean usePlatformFallbackKey,
            SecurityRequirementLevel securityLevel,
            AiProvider aiProvider,
            String modelName,
            BillingCurrency currency,
            String cardLast4);

    boolean verifyTransactionPaid(UUID transactionId);

    record BillingConfigSnapshot(
            boolean paymentBypassEnabled,
            BigDecimal pricePerStepEur,
            int defaultEstimatedSteps,
            boolean googleOAuthConfigured,
            String googleClientId) {}
}
