package com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "test_reports")
public class TestReportEntity {

    @Id
    @Column(name = "report_id")
    private UUID reportId;

    @Column(name = "execution_run_id", nullable = false, unique = true)
    private UUID executionRunId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @Column(name = "triggered_by_user_id", nullable = false)
    private String triggeredByUserId;

    @Column(name = "target_url", nullable = false, length = 2048)
    private String targetUrl;

    @Column(name = "browser_type", nullable = false)
    private String browserType;

    @Column(nullable = false)
    private boolean headless;

    @Column(name = "run_status", nullable = false)
    private String runStatus;

    @Column(name = "total_tests", nullable = false)
    private int totalTests;

    @Column(name = "completed_tests", nullable = false)
    private int completedTests;

    @Column(name = "success_count", nullable = false)
    private int successCount;

    @Column(name = "failed_count", nullable = false)
    private int failedCount;

    @Column(name = "error_count", nullable = false)
    private int errorCount;

    @Column(name = "pass_rate_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal passRatePercent;

    @Column(name = "total_duration_ms", nullable = false)
    private long totalDurationMs;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "generated_at")
    private Instant generatedAt;

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestExecutionResultEntity> results = new ArrayList<>();

    public TestReportEntity() {}

    public UUID getReportId() { return reportId; }
    public void setReportId(UUID reportId) { this.reportId = reportId; }
    public UUID getExecutionRunId() { return executionRunId; }
    public void setExecutionRunId(UUID executionRunId) { this.executionRunId = executionRunId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getCampaignId() { return campaignId; }
    public void setCampaignId(UUID campaignId) { this.campaignId = campaignId; }
    public String getTriggeredByUserId() { return triggeredByUserId; }
    public void setTriggeredByUserId(String triggeredByUserId) { this.triggeredByUserId = triggeredByUserId; }
    public String getTargetUrl() { return targetUrl; }
    public void setTargetUrl(String targetUrl) { this.targetUrl = targetUrl; }
    public String getBrowserType() { return browserType; }
    public void setBrowserType(String browserType) { this.browserType = browserType; }
    public boolean isHeadless() { return headless; }
    public void setHeadless(boolean headless) { this.headless = headless; }
    public String getRunStatus() { return runStatus; }
    public void setRunStatus(String runStatus) { this.runStatus = runStatus; }
    public int getTotalTests() { return totalTests; }
    public void setTotalTests(int totalTests) { this.totalTests = totalTests; }
    public int getCompletedTests() { return completedTests; }
    public void setCompletedTests(int completedTests) { this.completedTests = completedTests; }
    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }
    public int getFailedCount() { return failedCount; }
    public void setFailedCount(int failedCount) { this.failedCount = failedCount; }
    public int getErrorCount() { return errorCount; }
    public void setErrorCount(int errorCount) { this.errorCount = errorCount; }
    public BigDecimal getPassRatePercent() { return passRatePercent; }
    public void setPassRatePercent(BigDecimal passRatePercent) { this.passRatePercent = passRatePercent; }
    public long getTotalDurationMs() { return totalDurationMs; }
    public void setTotalDurationMs(long totalDurationMs) { this.totalDurationMs = totalDurationMs; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
    public List<TestExecutionResultEntity> getResults() { return results; }
    public void setResults(List<TestExecutionResultEntity> results) { this.results = results; }
}
