package com.qaplatform.quotabilling.domain.model;

import java.time.Instant;
import java.util.UUID;

public record QuotaReservation(
        UUID id,
        String userId,
        UUID projectId,
        UUID campaignId,
        String aiProvider,
        String modelName,
        long reservedTokens,
        ReservationStatus status,
        Instant expiresAt,
        Instant createdAt) {}
