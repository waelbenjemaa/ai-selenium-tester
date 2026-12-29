package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity;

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
@Table(name = "test_steps")
public class TestStepEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_id", nullable = false)
    private TestScenarioEntity scenario;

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

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public TestStepEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public TestScenarioEntity getScenario() { return scenario; }
    public void setScenario(TestScenarioEntity scenario) { this.scenario = scenario; }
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
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
