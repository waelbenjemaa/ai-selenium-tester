package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.KeySource;
import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import com.qaplatform.aiscenario.domain.port.out.QuotaPort;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.QuotaPolicyEntity;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.QuotaUsageLedgerEntity;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository.SpringDataQuotaPolicyRepository;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository.SpringDataQuotaUsageLedgerRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class QuotaPersistenceAdapter implements QuotaPort {

    private final SpringDataQuotaPolicyRepository policyRepo;
    private final SpringDataQuotaUsageLedgerRepository ledgerRepo;
    private final long defaultMonthlyTokenLimit;

    public QuotaPersistenceAdapter(
            SpringDataQuotaPolicyRepository policyRepo,
            SpringDataQuotaUsageLedgerRepository ledgerRepo,
            @Value("${platform.quota.default-monthly-token-limit:250000}") long defaultMonthlyTokenLimit) {
        this.policyRepo = policyRepo;
        this.ledgerRepo = ledgerRepo;
        this.defaultMonthlyTokenLimit = defaultMonthlyTokenLimit;
    }

    @Override
    @Transactional
    public QuotaUsage getOrInitCurrentQuota(String userId, UUID projectId) {
        String period = YearMonth.now(ZoneOffset.UTC).toString();
        QuotaPolicyEntity policy = policyRepo
                .findByUserIdAndProjectIdAndBillingPeriod(userId, projectId, period)
                .orElseGet(() -> createDefaultPolicy(userId, projectId, period));

        List<QuotaUsageLedgerEntity> entries = ledgerRepo
                .findByUserIdAndProjectIdAndBillingPeriod(userId, projectId, period);
        long consumed = entries.stream().mapToLong(QuotaUsageLedgerEntity::getTotalTokens).sum();
        BigDecimal cost = entries.stream()
                .map(QuotaUsageLedgerEntity::getEstimatedCostUsd)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new QuotaUsage(
                userId,
                projectId,
                period,
                policy.getMonthlyTokenLimit(),
                consumed,
                policy.getRemainingTokens(),
                cost);
    }

    @Override
    @Transactional
    public QuotaUsage recordUsageAndDecrement(
            String userId,
            UUID projectId,
            UUID campaignId,
            AiProvider provider,
            String modelName,
            long promptTokens,
            long completionTokens,
            BigDecimal estimatedCostUsd) {
        String period = YearMonth.now(ZoneOffset.UTC).toString();
        long totalTokens = promptTokens + completionTokens;

        QuotaPolicyEntity policy = policyRepo
                .findByUserIdAndProjectIdAndBillingPeriod(userId, projectId, period)
                .orElseGet(() -> createDefaultPolicy(userId, projectId, period));

        long updatedRemaining = Math.max(0L, policy.getRemainingTokens() - totalTokens);
        policy.setRemainingTokens(updatedRemaining);
        policy.setUpdatedAt(Instant.now());
        policyRepo.save(policy);

        QuotaUsageLedgerEntity ledger = new QuotaUsageLedgerEntity();
        ledger.setId(UUID.randomUUID());
        ledger.setUserId(userId);
        ledger.setProjectId(projectId);
        ledger.setCampaignId(campaignId);
        ledger.setAiProvider(provider.name());
        ledger.setModelName(modelName);
        ledger.setKeySource(KeySource.PLATFORM_FALLBACK.name());
        ledger.setPromptTokens(promptTokens);
        ledger.setCompletionTokens(completionTokens);
        ledger.setTotalTokens(totalTokens);
        ledger.setEstimatedCostUsd(estimatedCostUsd);
        ledger.setBillingPeriod(period);
        ledger.setRecordedAt(Instant.now());
        ledgerRepo.save(ledger);

        return getOrInitCurrentQuota(userId, projectId);
    }

    private QuotaPolicyEntity createDefaultPolicy(String userId, UUID projectId, String period) {
        QuotaPolicyEntity entity = new QuotaPolicyEntity();
        entity.setId(UUID.randomUUID());
        entity.setUserId(userId);
        entity.setProjectId(projectId);
        entity.setMonthlyTokenLimit(defaultMonthlyTokenLimit);
        entity.setRemainingTokens(defaultMonthlyTokenLimit);
        entity.setBillingPeriod(period);
        entity.setUpdatedAt(Instant.now());
        return policyRepo.save(entity);
    }
}
