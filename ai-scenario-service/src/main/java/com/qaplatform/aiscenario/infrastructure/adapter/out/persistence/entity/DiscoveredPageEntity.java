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
@Table(name = "discovered_pages")
public class DiscoveredPageEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private TestCampaignEntity campaign;

    @Column(name = "page_url", nullable = false, length = 2048)
    private String pageUrl;

    @Column(name = "page_title", nullable = false, length = 512)
    private String pageTitle;

    @Column(name = "page_path", nullable = false, length = 1024)
    private String pagePath;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "page", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PageFeatureEntity> features = new ArrayList<>();

    public DiscoveredPageEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public TestCampaignEntity getCampaign() { return campaign; }
    public void setCampaign(TestCampaignEntity campaign) { this.campaign = campaign; }
    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }
    public String getPageTitle() { return pageTitle; }
    public void setPageTitle(String pageTitle) { this.pageTitle = pageTitle; }
    public String getPagePath() { return pagePath; }
    public void setPagePath(String pagePath) { this.pagePath = pagePath; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public List<PageFeatureEntity> getFeatures() { return features; }
    public void setFeatures(List<PageFeatureEntity> features) { this.features = features; }
}
