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
@Table(name = "step_execution_logs")
public class StepExecutionLogEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_execution_id", nullable = false)
    private ScenarioExecutionEntity scenarioExecution;

    @Column(name = "step_order", nullable = false)
    private int stepOrder;

    @Column(name = "action_type", nullable = false)
    private String actionType;

    @Column(name = "target_locator", nullable = false, length = 1024)
    private String targetLocator;

    @Column(name = "input_value", nullable = false)
    private String inputValue;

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

    public StepExecutionLogEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public ScenarioExecutionEntity getScenarioExecution() { return scenarioExecution; }
    public void setScenarioExecution(ScenarioExecutionEntity scenarioExecution) { this.scenarioExecution = scenarioExecution; }
    public int getStepOrder() { return stepOrder; }
    public void setStepOrder(int stepOrder) { this.stepOrder = stepOrder; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getTargetLocator() { return targetLocator;}
    public void setTargetLocator(String targetLocator) { this.targetLocator = targetLocator; }
    public String getInputValue() { return inputValue; }
    public void setInputValue(String inputValue) { this.inputValue = inputValue; }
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
