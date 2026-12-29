package com.qaplatform.quotabilling.application.usecase;

import com.qaplatform.quotabilling.application.command.RecordLlmUsageCommand;
import com.qaplatform.quotabilling.domain.model.LlmUsageRecord;
import com.qaplatform.quotabilling.domain.model.ModelPricing;
import com.qaplatform.quotabilling.domain.port.in.RecordLlmUsageUseCase;
import com.qaplatform.quotabilling.domain.port.out.LlmUsageLedgerRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaReservationRepositoryPort;
import com.qaplatform.quotabilling.domain.service.CostCalculationDomainService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.UUID;

public class RecordLlmUsageService implements RecordLlmUsageUseCase {

    private final LlmUsageLedgerRepositoryPort ledgerRepositoryPort;
    private final QuotaReservationRepositoryPort reservationRepositoryPort;
    private final CostCalculationDomainService costCalculationService;

    public RecordLlmUsageService(
            LlmUsageLedgerRepositoryPort ledgerRepositoryPort,
            QuotaReservationRepositoryPort reservationRepositoryPort,
            CostCalculationDomainService costCalculationService) {
        this.ledgerRepositoryPort = ledgerRepositoryPort;
        this.reservationRepositoryPort = reservationRepositoryPort;
        this.costCalculationService = costCalculationService;
    }

    @Override
    public void record(RecordLlmUsageCommand command) {
        ModelPricing pricing = costCalculationService.resolvePricing(command.aiProvider(), command.modelName());
        BigDecimal totalCost = costCalculationService.computeTotalCostUsd(
                command.promptTokens(), command.completionTokens(), pricing);

        LlmUsageRecord record = new LlmUsageRecord(
                UUID.randomUUID(),
                command.reservationId(),
                command.userId(),
                command.projectId(),
                command.campaignId(),
                command.aiProvider(),
                command.modelName(),
                command.promptTokens(),
                command.completionTokens(),
                command.promptTokens() + command.completionTokens(),
                pricing.inputCostPer1M(),
                pricing.outputCostPer1M(),
                totalCost,
                YearMonth.now(ZoneOffset.UTC).toString(),
                Instant.now());

        ledgerRepositoryPort.save(record);
        if (command.reservationId() != null) {
            reservationRepositoryPort.markSettled(command.reservationId());
        }
    }
}
