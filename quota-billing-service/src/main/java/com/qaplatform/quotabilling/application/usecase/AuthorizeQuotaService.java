package com.qaplatform.quotabilling.application.usecase;

import com.qaplatform.quotabilling.application.command.AuthorizeQuotaCommand;
import com.qaplatform.quotabilling.application.dto.QuotaAuthorizationResultDto;
import com.qaplatform.quotabilling.domain.model.LlmUsageRecord;
import com.qaplatform.quotabilling.domain.model.QuotaPolicy;
import com.qaplatform.quotabilling.domain.model.QuotaReservation;
import com.qaplatform.quotabilling.domain.model.ReservationStatus;
import com.qaplatform.quotabilling.domain.port.in.AuthorizeQuotaUseCase;
import com.qaplatform.quotabilling.domain.port.out.LlmUsageLedgerRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaPolicyRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaReservationRepositoryPort;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class AuthorizeQuotaService implements AuthorizeQuotaUseCase {

    private final QuotaPolicyRepositoryPort policyRepositoryPort;
    private final QuotaReservationRepositoryPort reservationRepositoryPort;
    private final LlmUsageLedgerRepositoryPort ledgerRepositoryPort;

    public AuthorizeQuotaService(
            QuotaPolicyRepositoryPort policyRepositoryPort,
            QuotaReservationRepositoryPort reservationRepositoryPort,
            LlmUsageLedgerRepositoryPort ledgerRepositoryPort) {
        this.policyRepositoryPort = policyRepositoryPort;
        this.reservationRepositoryPort = reservationRepositoryPort;
        this.ledgerRepositoryPort = ledgerRepositoryPort;
    }

    @Override
    public QuotaAuthorizationResultDto authorize(AuthorizeQuotaCommand command) {
        QuotaPolicy policy = policyRepositoryPort
                .findEffectivePolicy(command.userId(), command.projectId(), command.aiProvider())
                .orElseGet(() -> QuotaPolicy.defaultPlatformPolicy(command.projectId()));

        String currentPeriod = YearMonth.now(ZoneOffset.UTC).toString();
        List<LlmUsageRecord> records = ledgerRepositoryPort.findByUserProjectAndPeriod(
                command.userId(), command.projectId(), currentPeriod);

        long consumedTokens = records.stream().mapToLong(LlmUsageRecord::totalTokens).sum();
        BigDecimal consumedCost = records.stream()
                .map(LlmUsageRecord::totalCostUsd)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Instant now = Instant.now();
        long reservedTokens = reservationRepositoryPort.sumActiveReservedTokens(
                command.userId(), command.projectId(), now);

        long projectedTokens = consumedTokens + reservedTokens + command.estimatedTokens();
        if (projectedTokens > policy.monthlyTokenLimit()) {
            long remaining = Math.max(0L, policy.monthlyTokenLimit() - consumedTokens - reservedTokens);
            return new QuotaAuthorizationResultDto(false, null, remaining, "MONTHLY_TOKEN_LIMIT_REACHED");
        }

        if (consumedCost.compareTo(policy.monthlyBudgetUsd()) >= 0) {
            long remaining = Math.max(0L, policy.monthlyTokenLimit() - consumedTokens - reservedTokens);
            return new QuotaAuthorizationResultDto(false, null, remaining, "MONTHLY_BUDGET_REACHED");
        }

        QuotaReservation reservation = new QuotaReservation(
                UUID.randomUUID(),
                command.userId(),
                command.projectId(),
                command.campaignId(),
                command.aiProvider(),
                command.modelName(),
                command.estimatedTokens(),
                ReservationStatus.RESERVED,
                now.plus(15, ChronoUnit.MINUTES),
                now);

        QuotaReservation saved = reservationRepositoryPort.save(reservation);
        long remainingAfter = Math.max(0L, policy.monthlyTokenLimit() - projectedTokens);
        return new QuotaAuthorizationResultDto(true, saved.id(), remainingAfter, "AUTHORIZED");
    }
}
