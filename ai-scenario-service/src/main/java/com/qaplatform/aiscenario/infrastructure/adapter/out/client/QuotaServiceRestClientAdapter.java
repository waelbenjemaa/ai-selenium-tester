package com.qaplatform.aiscenario.infrastructure.adapter.out.client;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.port.out.QuotaAuthorizationPort;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class QuotaServiceRestClientAdapter implements QuotaAuthorizationPort {

    private final RestClient restClient;

    public QuotaServiceRestClientAdapter(
            RestClient.Builder builder,
            @Value("${platform.clients.quota-service-base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public AuthorizationOutcome authorizePlatformFallbackUsage(
            String userId,
            UUID projectId,
            UUID campaignId,
            AiProvider aiProvider,
            String modelName,
            long estimatedTokens) {
        QuotaClientDto.AuthorizeRequest payload = new QuotaClientDto.AuthorizeRequest(
                userId, projectId, campaignId, aiProvider.name(), modelName, estimatedTokens);

        QuotaClientDto.AuthorizeResponse response = restClient.post()
                .uri("/api/v1/internal/quotas/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(QuotaClientDto.AuthorizeResponse.class);

        if (response == null) {
            return new AuthorizationOutcome(false, null, "EMPTY_QUOTA_RESPONSE");
        }
        return new AuthorizationOutcome(response.authorized(), response.reservationId(), response.reason());
    }
}
