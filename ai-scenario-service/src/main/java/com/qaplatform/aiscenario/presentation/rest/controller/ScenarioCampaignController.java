package com.qaplatform.aiscenario.presentation.rest.controller;

import com.qaplatform.aiscenario.application.command.ApplyTestDatasetCommand;
import com.qaplatform.aiscenario.application.command.GenerateRandomTestDataCommand;
import com.qaplatform.aiscenario.application.dto.GeneratedCampaignResultDto;
import com.qaplatform.aiscenario.application.dto.GeneratedTestDataOutcomeDto;
import com.qaplatform.aiscenario.domain.model.QuotaUsage;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.port.in.ApplyTestDatasetUseCase;
import com.qaplatform.aiscenario.domain.port.in.GenerateRandomTestDataUseCase;
import com.qaplatform.aiscenario.domain.port.in.GenerateSecurityScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.in.GenerateTestScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.in.GetCampaignScenariosUseCase;
import com.qaplatform.aiscenario.domain.port.in.GetQuotaUsageUseCase;
import com.qaplatform.aiscenario.presentation.rest.mapper.ScenarioRestMapper;
import com.qaplatform.aiscenario.presentation.rest.request.ApplyTestDatasetRequest;
import com.qaplatform.aiscenario.presentation.rest.request.GenerateRandomTestDataRequest;
import com.qaplatform.aiscenario.presentation.rest.request.GenerateScenariosRequest;
import com.qaplatform.aiscenario.presentation.rest.request.GenerateSecurityScenariosRequest;
import com.qaplatform.aiscenario.presentation.rest.response.CampaignScenariosResponse;
import com.qaplatform.aiscenario.presentation.rest.response.QuotaUsageResponse;
import com.qaplatform.aiscenario.presentation.rest.response.RandomTestDataResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/scenarios")
public class ScenarioCampaignController {

    private final GenerateTestScenariosUseCase generateUseCase;
    private final GenerateSecurityScenariosUseCase generateSecurityUseCase;
    private final GenerateRandomTestDataUseCase generateRandomTestDataUseCase;
    private final ApplyTestDatasetUseCase applyTestDatasetUseCase;
    private final GetCampaignScenariosUseCase getCampaignUseCase;
    private final GetQuotaUsageUseCase getQuotaUsageUseCase;
    private final ScenarioRestMapper restMapper;

    public ScenarioCampaignController(
            GenerateTestScenariosUseCase generateUseCase,
            GenerateSecurityScenariosUseCase generateSecurityUseCase,
            GenerateRandomTestDataUseCase generateRandomTestDataUseCase,
            ApplyTestDatasetUseCase applyTestDatasetUseCase,
            GetCampaignScenariosUseCase getCampaignUseCase,
            GetQuotaUsageUseCase getQuotaUsageUseCase,
            ScenarioRestMapper restMapper) {
        this.generateUseCase = generateUseCase;
        this.generateSecurityUseCase = generateSecurityUseCase;
        this.generateRandomTestDataUseCase = generateRandomTestDataUseCase;
        this.applyTestDatasetUseCase = applyTestDatasetUseCase;
        this.getCampaignUseCase = getCampaignUseCase;
        this.getQuotaUsageUseCase = getQuotaUsageUseCase;
        this.restMapper = restMapper;
    }

    @PostMapping("/generate")
    public ResponseEntity<CampaignScenariosResponse> generate(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody GenerateScenariosRequest request) {
        GeneratedCampaignResultDto result = generateUseCase.generate(restMapper.toCommand(userId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(restMapper.toResponse(result));
    }

    @PostMapping("/security/generate")
    public ResponseEntity<CampaignScenariosResponse> generateSecurity(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody GenerateSecurityScenariosRequest request) {
        GeneratedCampaignResultDto result = generateSecurityUseCase.generateSecurity(
                restMapper.toSecurityCommand(userId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(restMapper.toResponse(result));
    }

    @PostMapping("/{scenarioId}/test-data/random-ai")
    public ResponseEntity<RandomTestDataResponse> generateRandomTestData(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable UUID scenarioId,
            @RequestBody GenerateRandomTestDataRequest request) {
        GeneratedTestDataOutcomeDto outcome = generateRandomTestDataUseCase.generateRandomData(
                new GenerateRandomTestDataCommand(
                        userId, request.projectId(), scenarioId, request.aiProvider(),
                        request.modelName(), request.usePlatformFallbackKey(), request.userApiKey(),
                        request.categories(), request.count() != null ? request.count() : 3));
        return ResponseEntity.ok(RandomTestDataResponse.fromDto(outcome));
    }

    @PutMapping("/{scenarioId}/test-data")
    public ResponseEntity<TestScenario> applyTestDataset(
            @PathVariable UUID scenarioId,
            @Valid @RequestBody ApplyTestDatasetRequest request) {
        return ResponseEntity.ok(applyTestDatasetUseCase.applyDataset(
                new ApplyTestDatasetCommand(scenarioId, request.stepInputs())));
    }

    @GetMapping("/campaigns/{campaignId}")
    public ResponseEntity<CampaignScenariosResponse> getCampaign(@PathVariable UUID campaignId) {
        return getCampaignUseCase.getByCampaignId(campaignId)
                .map(restMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/projects/{projectId}")
    public ResponseEntity<List<CampaignScenariosResponse>> getProjectCampaigns(@PathVariable UUID projectId) {
        return ResponseEntity.ok(getCampaignUseCase.getByProjectId(projectId).stream()
                .map(restMapper::toResponse)
                .toList());
    }

    @GetMapping("/quotas/usage")
    public ResponseEntity<QuotaUsageResponse> getQuotaUsage(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam UUID projectId) {
        QuotaUsage usage = getQuotaUsageUseCase.getCurrentUsage(userId, projectId);
        return ResponseEntity.ok(QuotaUsageResponse.fromDomain(usage));
    }
}
