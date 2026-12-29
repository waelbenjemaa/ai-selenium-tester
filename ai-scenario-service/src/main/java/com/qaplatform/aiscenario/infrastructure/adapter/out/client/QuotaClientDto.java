package com.qaplatform.aiscenario.infrastructure.adapter.out.client;

import java.util.UUID;

public final class QuotaClientDto {
    private QuotaClientDto() {}

    public record AuthorizeRequest(
            String userId,
            UUID projectId,
            UUID campaignId,
            String aiProvider,
            String modelName,
            long estimatedTokens) {}

    public record AuthorizeResponse(
            boolean authorized,
            UUID reservationId,
            long remainingMonthlyTokens,
            String reason) {}
}
