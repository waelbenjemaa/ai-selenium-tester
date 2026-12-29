package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity;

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

@Entity
@Table(name = "test_scenarios")
public class TestScenarioEntity {

    @Id
    private UUID id;

    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feature_id", nullable = false)
    private PageFeatureEntity feature;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false, length = 512)
    private String title;

    private String description;

    @Column(name = "test_type", nullable = false)
    private String testType;

    private String preconditions;

    @Column(name = "expected_result", nullable = false)
    private String expectedResult;

    @Column(name = "scenario_kind", nullable = false)
    private String scenarioKind = "FUNCTIONAL";

    @Column(name = "security_level")
    private String securityLevel;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "scenario", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stepOrder ASC")
    private List<TestStepEntity> steps = new ArrayList<>();

    public TestScenarioEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getCampaignId() { return campaignId; }
    public void setCampaignId(UUID campaignId) { this.campaignId = campaignId; }
    public PageFeatureEntity getFeature() { return feature; }
    public void setFeature(PageFeatureEntity feature) { this.feature = feature; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }
    public String getPreconditions() { return preconditions; }
    public void setPreconditions(String preconditions) { this.preconditions = preconditions; }
    public String getExpectedResult() { return expectedResult; }
    public void setExpectedResult(String expectedResult) { this.expectedResult = expectedResult; }
    public String getScenarioKind() { return scenarioKind; }
    public void setScenarioKind(String scenarioKind) { this.scenarioKind = scenarioKind; }
    public String getSecurityLevel() { return securityLevel; }
    public void setSecurityLevel(String securityLevel) { this.securityLevel = securityLevel; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public List<TestStepEntity> getSteps() { return steps; }
    public void setSteps(List<TestStepEntity> steps) { this.steps = steps; }
}
