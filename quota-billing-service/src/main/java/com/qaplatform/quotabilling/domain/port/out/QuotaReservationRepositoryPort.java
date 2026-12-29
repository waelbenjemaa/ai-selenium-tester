package com.qaplatform.quotabilling.domain.port.out;

import com.qaplatform.quotabilling.domain.model.QuotaReservation;
import java.time.Instant;
import java.util.UUID;

public interface QuotaReservationRepositoryPort {
    QuotaReservation save(QuotaReservation reservation);
    long sumActiveReservedTokens(String userId, UUID projectId, Instant now);
    void markSettled(UUID reservationId);
}
