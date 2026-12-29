package com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "test_execution_results")
public class TestExecutionResultEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private TestReportEntity report;

    @Column(name = "scenario_id", nullable = false)
    private UUID scenarioId;

    @Column(name = "page_url", nullable = false, length = 2048)
    private String pageUrl;

    @Column(name = "page_title", nullable = false, length = 512)
    private String pageTitle;

    @Column(name = "feature_name", nullable = false)
    private String featureName;

    @Column(name = "scenario_code", nullable = false)
    private String scenarioCode;

    @Column(name = "scenario_title", nullable = false, length = 512)
    private String scenarioTitle;

    @Column(nullable = false)
    private String status;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "input_payload", nullable = false, columnDefinition = "jsonb")
    private String inputPayload;

    @Column(name = "expected_output", nullable = false)
    private String expectedOutput;

    @Column(name = "actual_output", nullable = false)
    private String actualOutput;

    @Column(name = "execution_logs", nullable = false)
    private String executionLogs;

    @Column(name = "error_stacktrace")
    private String errorStacktrace;

    @Column(name = "duration_ms", nullable = false)
    private long durationMs;

    @Column(name = "executed_at", nullable = false)
    private Instant executedAt;

    @OneToMany(mappedBy = "executionResult", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stepOrder ASC")
    private List<StepExecutionDetailEntity> stepDetails = new ArrayList<>();

    public TestExecutionResultEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public TestReportEntity getReport() { return report; }
    public void setReport(TestReportEntity report) { this.report = report; }
    public UUID getScenarioId() { return scenarioId; }
    public void setScenarioId(UUID scenarioId) { this.scenarioId = scenarioId; }
    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }
    public String getPageTitle() { return pageTitle; }
    public void setPageTitle(String pageTitle) { this.pageTitle = pageTitle; }
    public String getFeatureName() { return featureName; }
    public void setFeatureName(String featureName) { this.featureName = featureName; }
    public String getScenarioCode() { return scenarioCode; }
    public void setScenarioCode(String scenarioCode) { this.scenarioCode = scenarioCode; }
    public String getScenarioTitle() { return scenarioTitle; }
    public void setScenarioTitle(String scenarioTitle) { this.scenarioTitle = scenarioTitle; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getInputPayload() { return inputPayload; }
    public void setInputPayload(String inputPayload) { this.inputPayload = inputPayload; }
    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }
    public String getActualOutput() { return actualOutput; }
    public void setActualOutput(String actualOutput) { this.actualOutput = actualOutput; }
    public String getExecutionLogs() { return executionLogs; }
    public void setExecutionLogs(String executionLogs) { this.executionLogs = executionLogs; }
    public String getErrorStacktrace() { return errorStacktrace; }
    public void setErrorStacktrace(String errorStacktrace) { this.errorStacktrace = errorStacktrace; }
    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
    public Instant getExecutedAt() { return executedAt; }
    public void setExecutedAt(Instant executedAt) { this.executedAt = executedAt; }
    public List<StepExecutionDetailEntity> getStepDetails() { return stepDetails; }
    public void setStepDetails(List<StepExecutionDetailEntity> stepDetails) { this.stepDetails = stepDetails; }
}
