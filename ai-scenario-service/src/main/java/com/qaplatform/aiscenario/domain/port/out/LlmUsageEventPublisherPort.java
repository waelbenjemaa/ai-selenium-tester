package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import java.util.UUID;

public interface LlmUsageEventPublisherPort {
    void publishPlatformFallbackUsage(
            UUID reservationId,
            String userId,
            UUID projectId,
            UUID campaignId,
            AiProvider aiProvider,
            String modelName,
            long promptTokens,
            long completionTokens);
}
