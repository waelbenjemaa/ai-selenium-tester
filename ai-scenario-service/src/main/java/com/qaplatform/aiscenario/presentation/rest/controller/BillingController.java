package com.qaplatform.aiscenario.presentation.rest.controller;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.BillingCurrency;
import com.qaplatform.aiscenario.domain.model.BillingQuote;
import com.qaplatform.aiscenario.domain.model.PaymentTransaction;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.port.in.BillingAndPaymentUseCase;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/billing")
public class BillingController {

    private final BillingAndPaymentUseCase billingUseCase;

    public BillingController(BillingAndPaymentUseCase billingUseCase) {
        this.billingUseCase = billingUseCase;
    }

    @GetMapping("/config")
    public ResponseEntity<BillingAndPaymentUseCase.BillingConfigSnapshot> getConfig() {
        return ResponseEntity.ok(billingUseCase.getConfig());
    }

    @PostMapping("/quote")
    public ResponseEntity<BillingQuote> getQuote(@RequestBody QuoteRequest request) {
        return ResponseEntity.ok(billingUseCase.calculateQuote(
                request.stepCount(), request.campaignId(), request.usePlatformFallbackKey(),
                request.securityLevel(), request.aiProvider(), request.modelName(), request.currency()));
    }

    @PostMapping("/pay")
    public ResponseEntity<PaymentTransaction> pay(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(billingUseCase.processPayment(
                userId, request.projectId(), request.campaignId(), request.stepCount(),
                request.usePlatformFallbackKey(), request.securityLevel(), request.aiProvider(),
                request.modelName(), request.currency(), request.cardLast4()));
    }

    @GetMapping("/payments/{transactionId}/verify")
    public ResponseEntity<Map<String, Boolean>> verifyPayment(@PathVariable UUID transactionId) {
        return ResponseEntity.ok(Map.of("paid", billingUseCase.verifyTransactionPaid(transactionId)));
    }

    public record QuoteRequest(
            Integer stepCount, UUID campaignId, boolean usePlatformFallbackKey,
            SecurityRequirementLevel securityLevel, AiProvider aiProvider,
            String modelName, BillingCurrency currency) {}

    public record PaymentRequest(
            @NotNull UUID projectId, UUID campaignId, Integer stepCount,
            boolean usePlatformFallbackKey, SecurityRequirementLevel securityLevel,
            AiProvider aiProvider, String modelName, BillingCurrency currency, String cardLast4) {}
}
