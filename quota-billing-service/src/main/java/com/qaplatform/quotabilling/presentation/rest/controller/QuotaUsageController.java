package com.qaplatform.quotabilling.presentation.rest.controller;

import com.qaplatform.quotabilling.application.dto.QuotaUsageSummaryDto;
import com.qaplatform.quotabilling.application.query.GetQuotaUsageQuery;
import com.qaplatform.quotabilling.domain.port.in.GetQuotaUsageSummaryUseCase;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/quotas")
public class QuotaUsageController {

    private final GetQuotaUsageSummaryUseCase summaryUseCase;

    public QuotaUsageController(GetQuotaUsageSummaryUseCase summaryUseCase) {
        this.summaryUseCase = summaryUseCase;
    }

    @GetMapping("/usage")
    public ResponseEntity<QuotaUsageSummaryDto> getUsage(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam UUID projectId) {
        return ResponseEntity.ok(summaryUseCase.getSummary(new GetQuotaUsageQuery(userId, projectId)));
    }
}
