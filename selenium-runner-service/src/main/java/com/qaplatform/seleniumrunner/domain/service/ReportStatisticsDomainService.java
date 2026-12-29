package com.qaplatform.seleniumrunner.domain.service;

import com.qaplatform.seleniumrunner.domain.model.TestExecutionResult;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.model.TestStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class ReportStatisticsDomainService {

    public TestReport applyProgressStatistics(TestReport report, List<TestExecutionResult> results) {
        AggregatedStats stats = computeStats(results);
        return report.withProgress(
                results, stats.success, stats.failed, stats.error, stats.passRate, stats.durationMs);
    }

    public TestReport finalizeReportStatistics(TestReport report, List<TestExecutionResult> results) {
        AggregatedStats stats = computeStats(results);
        return report.completed(
                results, stats.success, stats.failed, stats.error, stats.passRate, stats.durationMs);
    }

    private AggregatedStats computeStats(List<TestExecutionResult> results) {
        int success = 0;
        int failed = 0;
        int error = 0;
        long durationMs = 0L;

        for (TestExecutionResult r : results) {
            durationMs += r.durationMs();
            if (r.status() == TestStatus.SUCCESS) {
                success++;
            } else if (r.status() == TestStatus.FAILED) {
                failed++;
            } else {
                error++;
            }
        }

        BigDecimal passRate = results.isEmpty()
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.valueOf(success)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(results.size()), 2, RoundingMode.HALF_UP);

        return new AggregatedStats(success, failed, error, passRate, durationMs);
    }

    private record AggregatedStats(int success, int failed, int error, BigDecimal passRate, long durationMs) {}
}
