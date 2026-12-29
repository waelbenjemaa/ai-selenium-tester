package com.qaplatform.quotabilling.infrastructure.config;

import com.qaplatform.quotabilling.application.usecase.AuthorizeQuotaService;
import com.qaplatform.quotabilling.application.usecase.GetQuotaUsageSummaryService;
import com.qaplatform.quotabilling.application.usecase.RecordLlmUsageService;
import com.qaplatform.quotabilling.domain.port.in.AuthorizeQuotaUseCase;
import com.qaplatform.quotabilling.domain.port.in.GetQuotaUsageSummaryUseCase;
import com.qaplatform.quotabilling.domain.port.in.RecordLlmUsageUseCase;
import com.qaplatform.quotabilling.domain.port.out.LlmUsageLedgerRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaPolicyRepositoryPort;
import com.qaplatform.quotabilling.domain.port.out.QuotaReservationRepositoryPort;
import com.qaplatform.quotabilling.domain.service.CostCalculationDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuotaBeanConfig {

    @Bean
    public CostCalculationDomainService costCalculationDomainService() {
        return new CostCalculationDomainService();
    }

    @Bean
    public AuthorizeQuotaUseCase authorizeQuotaUseCase(
            QuotaPolicyRepositoryPort policyRepo,
            QuotaReservationRepositoryPort reservationRepo,
            LlmUsageLedgerRepositoryPort ledgerRepo) {
        return new AuthorizeQuotaService(policyRepo, reservationRepo, ledgerRepo);
    }

    @Bean
    public RecordLlmUsageUseCase recordLlmUsageUseCase(
            LlmUsageLedgerRepositoryPort ledgerRepo,
            QuotaReservationRepositoryPort reservationRepo,
            CostCalculationDomainService costCalculationService) {
        return new RecordLlmUsageService(ledgerRepo, reservationRepo, costCalculationService);
    }

    @Bean
    public GetQuotaUsageSummaryUseCase getQuotaUsageSummaryUseCase(
            QuotaPolicyRepositoryPort policyRepo,
            QuotaReservationRepositoryPort reservationRepo,
            LlmUsageLedgerRepositoryPort ledgerRepo) {
        return new GetQuotaUsageSummaryService(policyRepo, reservationRepo, ledgerRepo);
    }
}
