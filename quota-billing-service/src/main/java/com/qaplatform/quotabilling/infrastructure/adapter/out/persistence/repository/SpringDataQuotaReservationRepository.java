package com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.entity.QuotaReservationEntity;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataQuotaReservationRepository extends JpaRepository<QuotaReservationEntity, UUID> {

    @Query("SELECT COALESCE(SUM(r.reservedTokens), 0) FROM QuotaReservationEntity r "
            + "WHERE r.userId = :userId AND r.projectId = :projectId "
            + "AND r.status = 'RESERVED' AND r.expiresAt > :now")
    long sumActiveReservedTokens(
            @Param("userId") String userId,
            @Param("projectId") UUID projectId,
            @Param("now") Instant now);
}
