package com.qaplatform.seleniumrunner.infrastructure.adapter.out.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.qaplatform.seleniumrunner.domain.port.out.BillingVerificationPort;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BillingVerificationRestAdapter implements BillingVerificationPort {

    private final RestClient restClient;

    public BillingVerificationRestAdapter(
            RestClient.Builder builder,
            @Value("${platform.clients.scenario-service-base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public boolean isPaymentVerified(UUID paymentTransactionId) {
        if (paymentTransactionId == null) {
            return false;
        }
        try {
            JsonNode node = restClient.get()
                    .uri("/api/v1/billing/payments/{id}/verify", paymentTransactionId)
                    .retrieve()
                    .body(JsonNode.class);
            return node != null && node.path("paid").asBoolean(false);
        } catch (Exception ex) {
            return false;
        }
    }
}
