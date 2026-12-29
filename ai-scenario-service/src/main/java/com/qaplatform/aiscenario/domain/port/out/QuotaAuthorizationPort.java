package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import java.util.UUID;

public interface QuotaAuthorizationPort {
    AuthorizationOutcome authorizePlatformFallbackUsage(
            String userId,
            UUID projectId,
            UUID campaignId,
            AiProvider aiProvider,
            String modelName,
            long estimatedTokens);

    record AuthorizationOutcome(boolean authorized, UUID reservationId, String reason) {}
}
