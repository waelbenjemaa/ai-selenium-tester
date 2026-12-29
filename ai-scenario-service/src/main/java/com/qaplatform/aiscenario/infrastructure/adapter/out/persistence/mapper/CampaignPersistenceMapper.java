package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.mapper;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CampaignStatus;
import com.qaplatform.aiscenario.domain.model.DiscoveredPage;
import com.qaplatform.aiscenario.domain.model.PageFeature;
import com.qaplatform.aiscenario.domain.model.ScenarioKind;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestCampaign;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.model.TestStep;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.DiscoveredPageEntity;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.PageFeatureEntity;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.TestCampaignEntity;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.TestScenarioEntity;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.TestStepEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CampaignPersistenceMapper {

    public TestCampaignEntity toEntity(TestCampaign domain) {
        TestCampaignEntity entity = new TestCampaignEntity();
        entity.setId(domain.id());
        entity.setProjectId(domain.projectId());
        entity.setCreatedByUserId(domain.createdByUserId());
        entity.setTargetUrl(domain.targetUrl());
        entity.setAiProvider(domain.aiProvider().name());
        entity.setModelName(domain.modelName());
        entity.setUsedPlatformFallbackKey(domain.usedPlatformFallbackKey());
        entity.setPreAuthEnabled(domain.preAuthEnabled());
        entity.setPreAuthLoginUrl(domain.preAuthLoginUrl());
        entity.setSecurityLevel(domain.securityLevel() != null ? domain.securityLevel().name() : null);
        entity.setStatus(domain.status().name());
        entity.setErrorMessage(domain.errorMessage());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());

        for (DiscoveredPage page : domain.pages()) {
            DiscoveredPageEntity pageEntity = new DiscoveredPageEntity();
            pageEntity.setId(page.id() != null ? page.id() : UUID.randomUUID());
            pageEntity.setCampaign(entity);
            pageEntity.setPageUrl(page.pageUrl());
            pageEntity.setPageTitle(page.pageTitle());
            pageEntity.setPagePath(page.pagePath());

            for (PageFeature feature : page.features()) {
                PageFeatureEntity featureEntity = new PageFeatureEntity();
                featureEntity.setId(feature.id() != null ? feature.id() : UUID.randomUUID());
                featureEntity.setPage(pageEntity);
                featureEntity.setName(feature.name());
                featureEntity.setDescription(feature.description());
                featureEntity.setPriority(feature.priority());

                for (TestScenario sc : feature.scenarios()) {
                    TestScenarioEntity scEntity = new TestScenarioEntity();
                    scEntity.setId(sc.id() != null ? sc.id() : UUID.randomUUID());
                    scEntity.setCampaignId(domain.id());
                    scEntity.setFeature(featureEntity);
                    scEntity.setCode(sc.code());
                    scEntity.setTitle(sc.title());
                    scEntity.setDescription(sc.description());
                    scEntity.setTestType(sc.testType());
                    scEntity.setPreconditions(sc.preconditions());
                    scEntity.setExpectedResult(sc.expectedResult());
                    scEntity.setScenarioKind(sc.scenarioKind() != null
                            ? sc.scenarioKind().name() : ScenarioKind.FUNCTIONAL.name());
                    scEntity.setSecurityLevel(sc.securityLevel() != null ? sc.securityLevel().name() : null);

                    for (TestStep step : sc.steps()) {
                        TestStepEntity stepEntity = new TestStepEntity();
                        stepEntity.setId(step.id() != null ? step.id() : UUID.randomUUID());
                        stepEntity.setScenario(scEntity);
                        stepEntity.setStepOrder(step.stepOrder());
                        stepEntity.setActionType(step.actionType());
                        stepEntity.setLocatorStrategy(step.locatorStrategy());
                        stepEntity.setLocatorValue(step.locatorValue());
                        stepEntity.setInputData(step.inputData());
                        stepEntity.setExpectedOutput(step.expectedOutput());
                        scEntity.getSteps().add(stepEntity);
                    }
                    featureEntity.getScenarios().add(scEntity);
                }
                pageEntity.getFeatures().add(featureEntity);
            }
            entity.getPages().add(pageEntity);
        }
        return entity;
    }

    public TestCampaign toDomain(TestCampaignEntity entity) {
        List<DiscoveredPage> pages = entity.getPages().stream()
                .map(p -> new DiscoveredPage(
                        p.getId(), p.getPageUrl(), p.getPageTitle(), p.getPagePath(),
                        p.getFeatures().stream()
                                .map(f -> new PageFeature(
                                        f.getId(), f.getName(), f.getDescription(), f.getPriority(),
                                        f.getScenarios().stream()
                                                .map(s -> new TestScenario(
                                                        s.getId(), s.getCode(), s.getTitle(), s.getDescription(),
                                                        s.getTestType(), s.getPreconditions(), s.getExpectedResult(),
                                                        s.getScenarioKind() != null
                                                                ? ScenarioKind.valueOf(s.getScenarioKind())
                                                                : ScenarioKind.FUNCTIONAL,
                                                        s.getSecurityLevel() != null
                                                                ? SecurityRequirementLevel.valueOf(s.getSecurityLevel())
                                                                : null,
                                                        s.getSteps().stream()
                                                                .map(st -> new TestStep(
                                                                        st.getId(), st.getStepOrder(), st.getActionType(),
                                                                        st.getLocatorStrategy(), st.getLocatorValue(),
                                                                        st.getInputData(), st.getExpectedOutput()))
                                                                .toList()))
                                                .toList()))
                                .toList()))
                .toList();

        return new TestCampaign(
                entity.getId(), entity.getProjectId(), entity.getCreatedByUserId(),
                entity.getTargetUrl(), AiProvider.valueOf(entity.getAiProvider()),
                entity.getModelName(), entity.isUsedPlatformFallbackKey(),
                entity.isPreAuthEnabled(), entity.getPreAuthLoginUrl(),
                entity.getSecurityLevel() != null ? SecurityRequirementLevel.valueOf(entity.getSecurityLevel()) : null,
                CampaignStatus.valueOf(entity.getStatus()), entity.getErrorMessage(),
                entity.getCreatedAt(), entity.getUpdatedAt(), pages);
    }
}
