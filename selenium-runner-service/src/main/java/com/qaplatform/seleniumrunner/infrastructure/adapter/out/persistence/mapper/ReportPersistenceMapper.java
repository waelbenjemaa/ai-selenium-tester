package com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qaplatform.seleniumrunner.domain.model.BrowserType;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRunStatus;
import com.qaplatform.seleniumrunner.domain.model.StepExecutionDetail;
import com.qaplatform.seleniumrunner.domain.model.TestExecutionResult;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.model.TestStatus;
import com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.entity.StepExecutionDetailEntity;
import com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.entity.TestExecutionResultEntity;
import com.qaplatform.seleniumrunner.infrastructure.adapter.out.persistence.entity.TestReportEntity;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ReportPersistenceMapper {

    private final ObjectMapper objectMapper;

    public ReportPersistenceMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void applyToEntity(TestReport domain, TestReportEntity entity) {
        entity.setReportId(domain.reportId());
        entity.setExecutionRunId(domain.executionRunId());
        entity.setProjectId(domain.projectId());
        entity.setCampaignId(domain.campaignId());
        entity.setTriggeredByUserId(domain.triggeredByUserId());
        entity.setTargetUrl(domain.targetUrl());
        entity.setBrowserType(domain.browserType().name());
        entity.setHeadless(domain.headless());
        entity.setRunStatus(domain.runStatus().name());
        entity.setTotalTests(domain.totalTests());
        entity.setCompletedTests(domain.completedTests());
        entity.setSuccessCount(domain.successCount());
        entity.setFailedCount(domain.failedCount());
        entity.setErrorCount(domain.errorCount());
        entity.setPassRatePercent(domain.passRatePercent());
        entity.setTotalDurationMs(domain.totalDurationMs());
        entity.setErrorMessage(domain.errorMessage());
        entity.setStartedAt(domain.startedAt());
        entity.setGeneratedAt(domain.generatedAt());

        entity.getResults().clear();
        for (TestExecutionResult r : domain.results()) {
            TestExecutionResultEntity re = new TestExecutionResultEntity();
            re.setId(r.id());
            re.setReport(entity);
            re.setScenarioId(r.scenarioId());
            re.setPageUrl(r.pageUrl());
            re.setPageTitle(r.pageTitle());
            re.setFeatureName(r.featureName());
            re.setScenarioCode(r.scenarioCode());
            re.setScenarioTitle(r.scenarioTitle());
            re.setStatus(r.status().name());
            re.setInputPayload(writeJson(r.inputs()));
            re.setExpectedOutput(r.expectedOutput());
            re.setActualOutput(r.actualOutput());
            re.setExecutionLogs(String.join("\n", r.logs()));
            re.setErrorStacktrace(r.errorStacktrace());
            re.setDurationMs(r.durationMs());
            re.setExecutedAt(r.executedAt());

            for (StepExecutionDetail step : r.stepDetails()) {
                StepExecutionDetailEntity se = new StepExecutionDetailEntity();
                se.setId(step.id());
                se.setExecutionResult(re);
                se.setStepOrder(step.stepOrder());
                se.setActionType(step.actionType());
                se.setLocatorStrategy(step.locatorStrategy());
                se.setLocatorValue(step.locatorValue());
                se.setInputData(step.inputData());
                se.setExpectedOutput(step.expectedOutput());
                se.setOutputObtained(step.outputObtained());
                se.setStatus(step.status().name());
                se.setLogMessage(step.logMessage());
                se.setDurationMs(step.durationMs());
                se.setExecutedAt(step.executedAt());
                re.getStepDetails().add(se);
            }
            entity.getResults().add(re);
        }
    }

    public TestReport toDomain(TestReportEntity entity) {
        List<TestExecutionResult> results = entity.getResults().stream()
                .map(re -> new TestExecutionResult(
                        re.getId(),
                        re.getScenarioId(),
                        re.getPageUrl(),
                        re.getPageTitle(),
                        re.getFeatureName(),
                        re.getScenarioCode(),
                        re.getScenarioTitle(),
                        TestStatus.valueOf(re.getStatus()),
                        readJson(re.getInputPayload()),
                        re.getExpectedOutput(),
                        re.getActualOutput(),
                        re.getExecutionLogs().isBlank()
                                ? List.of()
                                : Arrays.asList(re.getExecutionLogs().split("\n")),
                        re.getErrorStacktrace(),
                        re.getDurationMs(),
                        re.getExecutedAt(),
                        re.getStepDetails().stream()
                                .map(se -> new StepExecutionDetail(
                                        se.getId(),
                                        se.getStepOrder(),
                                        se.getActionType(),
                                        se.getLocatorStrategy(),
                                        se.getLocatorValue(),
                                        se.getInputData(),
                                        se.getExpectedOutput(),
                                        se.getOutputObtained(),
                                        TestStatus.valueOf(se.getStatus()),
                                        se.getLogMessage(),
                                        se.getDurationMs(),
                                        se.getExecutedAt()))
                                .toList()))
                .toList();

        return new TestReport(
                entity.getReportId(),
                entity.getExecutionRunId(),
                entity.getProjectId(),
                entity.getCampaignId(),
                entity.getTriggeredByUserId(),
                entity.getTargetUrl(),
                BrowserType.valueOf(entity.getBrowserType()),
                entity.isHeadless(),
                ExecutionRunStatus.valueOf(entity.getRunStatus()),
                entity.getTotalTests(),
                entity.getCompletedTests(),
                entity.getSuccessCount(),
                entity.getFailedCount(),
                entity.getErrorCount(),
                entity.getPassRatePercent(),
                entity.getTotalDurationMs(),
                entity.getErrorMessage(),
                entity.getStartedAt(),
                entity.getGeneratedAt(),
                results);
    }

    private String writeJson(Map<String, String> inputs) {
        try {
            return objectMapper.writeValueAsString(inputs == null ? Map.of() : inputs);
        } catch (Exception ex) {
            return "{}";
        }
    }

    private Map<String, String> readJson(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return Map.of();
        }
    }
}
