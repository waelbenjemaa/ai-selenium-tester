package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "page_features")
public class PageFeatureEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "page_id", nullable = false)
    private DiscoveredPageEntity page;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private String priority;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "feature", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestScenarioEntity> scenarios = new ArrayList<>();

    public PageFeatureEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public DiscoveredPageEntity getPage() { return page; }
    public void setPage(DiscoveredPageEntity page) { this.page = page; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public List<TestScenarioEntity> getScenarios() { return scenarios; }
    public void setScenarios(List<TestScenarioEntity> scenarios) { this.scenarios = scenarios; }
}
