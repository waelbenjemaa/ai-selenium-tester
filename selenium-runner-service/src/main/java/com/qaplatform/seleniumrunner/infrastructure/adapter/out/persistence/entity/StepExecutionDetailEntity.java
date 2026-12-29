package com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "step_execution_details")
public class StepExecutionDetailEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "execution_result_id", nullable = false)
    private TestExecutionResultEntity executionResult;

    @Column(name = "step_order", nullable = false)
    private int stepOrder;

    @Column(name = "action_type", nullable = false)
    private String actionType;

    @Column(name = "locator_strategy", nullable = false)
    private String locatorStrategy;

    @Column(name = "locator_value", nullable = false, length = 1024)
    private String locatorValue;

    @Column(name = "input_data", nullable = false)
    private String inputData;

    @Column(name = "expected_output", nullable = false)
    private String expectedOutput;

    @Column(name = "output_obtained", nullable = false)
    private String outputObtained;

    @Column(nullable = false)
    private String status;

    @Column(name = "log_message", nullable = false)
    private String logMessage;

    @Column(name = "duration_ms", nullable = false)
    private long durationMs;

    @Column(name = "executed_at", nullable = false)
    private Instant executedAt;

    public StepExecutionDetailEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public TestExecutionResultEntity getExecutionResult() { return executionResult; }
    public void setExecutionResult(TestExecutionResultEntity executionResult) { this.executionResult = executionResult; }
    public int getStepOrder() { return stepOrder; }
    public void setStepOrder(int stepOrder) { this.stepOrder = stepOrder; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getLocatorStrategy() { return locatorStrategy; }
    public void setLocatorStrategy(String locatorStrategy) { this.locatorStrategy = locatorStrategy; }
    public String getLocatorValue() { return locatorValue; }
    public void setLocatorValue(String locatorValue) { this.locatorValue = locatorValue; }
    public String getInputData() { return inputData; }
    public void setInputData(String inputData) { this.inputData = inputData; }
    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }
    public String getOutputObtained() { return outputObtained; }
    public void setOutputObtained(String outputObtained) { this.outputObtained = outputObtained; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLogMessage() { return logMessage; }
    public void setLogMessage(String logMessage) { this.logMessage = logMessage; }
    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
    public Instant getExecutedAt() { return executedAt; }
    public void setExecutedAt(Instant executedAt) { this.executedAt = executedAt; }
}
