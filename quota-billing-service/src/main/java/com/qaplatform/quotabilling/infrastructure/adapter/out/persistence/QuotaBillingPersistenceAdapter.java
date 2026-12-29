package com.qaplatform.quotabilling.infrastructure.adapter.out.persistence;

import com.qaplatform.quotabilling.domain.model.LlmUsageRecord;
import com.qaplatform.quotabilling.domain.model.QuotaPolicy;
import com.qaplatform.quotabilling.domain.model.QuotaReservation;
import com.qaplatform.quotabilling.domain.model.ReservationStatus;
import com.qaplatform.quotabilling.domain.port.out.LlmUsageLedgerRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaPolicyRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaReservationRepositoryPort;
import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.entity.LlmUsageLedgerEntity;
import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.entity.QuotaPolicyEntity;
import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.entity.QuotaReservationEntity;
import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.repository.SpringDataLlmUsageLedgerRepository;
import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.repository.SpringDataQuotaPolicyRepository;
import com.qaplatform.quotabilling.infrastructure.adapter.out.persistence.repository.SpringDataQuotaReservationRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class QuotaBillingPersistenceAdapter implements
        QuotaPolicyRepositoryPort,
        QuotaReservationRepositoryPort,
        LlmUsageLedgerRepositoryPort {

    private final SpringDataQuotaPolicyRepository policyRepo;
    private final SpringDataQuotaReservationRepository reservationRepo;
    private final SpringDataLlmUsageLedgerRepository ledgerRepo;

    public QuotaBillingPersistenceAdapter(
            SpringDataQuotaPolicyRepository policyRepo,
            SpringDataQuotaReservationRepository reservationRepo,
            SpringDataLlmUsageLedgerRepository ledgerRepo) {
        this.policyRepo = policyRepo;
        this.reservationRepo = reservationRepo;
        this.ledgerRepo = ledgerRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<QuotaPolicy> findEffectivePolicy(String userId, UUID projectId, String aiProvider) {
        return policyRepo.findFirstByProjectIdAndAiProviderAndActiveTrue(projectId, aiProvider)
                .or(() -> policyRepo.findFirstByProjectIdAndAiProviderAndActiveTrue(projectId, "ALL"))
                .or(() -> policyRepo.findFirstByUserIdAndAiProviderAndActiveTrue(userId, aiProvider))
                .or(() -> policyRepo.findFirstByUserIdAndAiProviderAndActiveTrue(userId, "ALL"))
                .map(this::toDomainPolicy);
    }

    @Override
    @Transactional
    public QuotaReservation save(QuotaReservation r) {
        QuotaReservationEntity e = new QuotaReservationEntity();
        e.setId(r.id());
        e.setUserId(r.userId());
        e.setProjectId(r.projectId());
        e.setCampaignId(r.campaignId());
        e.setAiProvider(r.aiProvider());
        e.setModelName(r.modelName());
        e.setReservedTokens(r.reservedTokens());
        e.setStatus(r.status().name());
        e.setExpiresAt(r.expiresAt());
        e.setCreatedAt(r.createdAt());
        e.setUpdatedAt(Instant.now());
        QuotaReservationEntity saved = reservationRepo.save(e);
        return new QuotaReservation(saved.getId(), saved.getUserId(), saved.getProjectId(),
                saved.getCampaignId(), saved.getAiProvider(), saved.getModelName(),
                saved.getReservedTokens(), ReservationStatus.valueOf(saved.getStatus()),
                saved.getExpiresAt(), saved.getCreatedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public long sumActiveReservedTokens(String userId, UUID projectId, Instant now) {
        return reservationRepo.sumActiveReservedTokens(userId, projectId, now);
    }

    @Override
    @Transactional
    public void markSettled(UUID reservationId) {
        reservationRepo.findById(reservationId).ifPresent(entity -> {
            entity.setStatus(ReservationStatus.SETTLED.name());
            entity.setUpdatedAt(Instant.now());
            reservationRepo.save(entity);
        });
    }

    @Override
    @Transactional
    public LlmUsageRecord save(LlmUsageRecord r) {
        LlmUsageLedgerEntity e = new LlmUsageLedgerEntity();
        e.setId(r.id());
        e.setReservationId(r.reservationId());
        e.setUserId(r.userId());
        e.setProjectId(r.projectId());
        e.setCampaignId(r.campaignId());
        e.setAiProvider(r.aiProvider());
        e.setModelName(r.modelName());
        e.setKeySource("PLATFORM_FALLBACK");
        e.setPromptTokens(r.promptTokens());
        e.setCompletionTokens(r.completionTokens());
        e.setUnitCostInputPer1M(r.unitCostInputPer1M());
        e.setUnitCostOutputPer1M(r.unitCostOutputPer1M());
        e.setTotalCostUsd(r.totalCostUsd());
        e.setBillingPeriod(r.billingPeriod());
        e.setRecordedAt(r.recordedAt());
        LlmUsageLedgerEntity saved = ledgerRepo.save(e);
        return toDomainLedger(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LlmUsageRecord> findByUserProjectAndPeriod(String userId, UUID projectId, String billingPeriod) {
        return ledgerRepo.findByUserIdAndProjectIdAndBillingPeriod(userId, projectId, billingPeriod)
                .stream()
                .map(this::toDomainLedger)
                .toList();
    }

    private QuotaPolicy toDomainPolicy(QuotaPolicyEntity e) {
        return new QuotaPolicy(e.getId(), e.getScopeType(), e.getUserId(), e.getProjectId(),
                e.getAiProvider(), e.getMonthlyTokenLimit(), e.getMonthlyBudgetUsd(), e.isActive());
    }

    private LlmUsageRecord toDomainLedger(LlmUsageLedgerEntity e) {
        long total = e.getPromptTokens() + e.getCompletionTokens();
        return new LlmUsageRecord(e.getId(), e.getReservationId(), e.getUserId(), e.getProjectId(),
                e.getCampaignId(), e.getAiProvider(), e.getModelName(), e.getPromptTokens(),
                e.getCompletionTokens(), total, e.getUnitCostInputPer1M(),
                e.getUnitCostOutputPer1M(), e.getTotalCostUsd(), e.getBillingPeriod(), e.getRecordedAt());
    }
}
