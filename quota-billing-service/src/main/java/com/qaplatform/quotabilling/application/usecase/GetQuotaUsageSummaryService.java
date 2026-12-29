package com.qaplatform.quotabilling.application.usecase;

import com.qaplatform.quotabilling.application.dto.QuotaUsageSummaryDto;
import com.qaplatform.quotabilling.application.query.GetQuotaUsageQuery;
import com.qaplatform.quotabilling.domain.model.LlmUsageRecord;
import com.qaplatform.quotabilling.domain.model.QuotaPolicy;
import com.qaplatform.quotabilling.domain.port.in.GetQuotaUsageSummaryUseCase;
import com.qaplatform.quotabilling.domain.port.out.LlmUsageLedgerRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaPolicyRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaReservationRepositoryPort;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GetQuotaUsageSummaryService implements GetQuotaUsageSummaryUseCase {

    private final QuotaPolicyRepositoryPort policyRepositoryPort;
    private final QuotaReservationRepositoryPort reservationRepositoryPort;
    private final LlmUsageLedgerRepositoryPort ledgerRepositoryPort;

    public GetQuotaUsageSummaryService(
            QuotaPolicyRepositoryPort policyRepositoryPort,
            QuotaReservationRepositoryPort reservationRepositoryPort,
            LlmUsageLedgerRepositoryPort ledgerRepositoryPort) {
        this.policyRepositoryPort = policyRepositoryPort;
        this.reservationRepositoryPort = reservationRepositoryPort;
        this.ledgerRepositoryPort = ledgerRepositoryPort;
    }

    @Override
    public QuotaUsageSummaryDto getSummary(GetQuotaUsageQuery query) {
        QuotaPolicy policy = policyRepositoryPort
                .findEffectivePolicy(query.userId(), query.projectId(), "ALL")
                .orElseGet(() -> QuotaPolicy.defaultPlatformPolicy(query.projectId()));

        String period = YearMonth.now(ZoneOffset.UTC).toString();
        List<LlmUsageRecord> records = ledgerRepositoryPort.findByUserProjectAndPeriod(
                query.userId(), query.projectId(), period);

        long consumedTokens = records.stream().mapToLong(LlmUsageRecord::totalTokens).sum();
        long reservedTokens = reservationRepositoryPort.sumActiveReservedTokens(
                query.userId(), query.projectId(), Instant.now());
        long remaining = Math.max(0L, policy.monthlyTokenLimit() - consumedTokens - reservedTokens);
        BigDecimal totalCost = records.stream()
                .map(LlmUsageRecord::totalCostUsd)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, List<LlmUsageRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(r -> r.aiProvider() + "|" + r.modelName()));

        List<QuotaUsageSummaryDto.ProviderBreakdown> breakdown = grouped.values().stream()
                .map(group -> {
                    LlmUsageRecord first = group.get(0);
                    long pTokens = group.stream().mapToLong(LlmUsageRecord::promptTokens).sum();
                    long cTokens = group.stream().mapToLong(LlmUsageRecord::completionTokens).sum();
                    BigDecimal cost = group.stream()
                            .map(LlmUsageRecord::totalCostUsd)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new QuotaUsageSummaryDto.ProviderBreakdown(
                            first.aiProvider(), first.modelName(), pTokens, cTokens, cost);
                })
                .toList();

        return new QuotaUsageSummaryDto(
                query.userId(),
                query.projectId(),
                period,
                policy.monthlyTokenLimit(),
                consumedTokens,
                reservedTokens,
                remaining,
                policy.monthlyBudgetUsd(),
                totalCost,
                breakdown);
    }
}
