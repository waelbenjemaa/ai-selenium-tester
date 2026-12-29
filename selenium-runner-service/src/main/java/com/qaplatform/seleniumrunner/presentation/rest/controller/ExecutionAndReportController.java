package com.qaplatform.seleniumrunner.presentation.rest.controller;

import com.qaplatform.seleniumrunner.application.command.StartExecutionCommand;
import com.qaplatform.seleniumrunner.application.dto.ExecutionStatusDto;
import com.qaplatform.seleniumrunner.application.dto.ExportedReportDto;
import com.qaplatform.seleniumrunner.domain.model.ExportFormat;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.port.in.ExportTestReportUseCase;
import com.qaplatform.seleniumrunner.domain.port.in.GetExecutionStatusUseCase;
import com.qaplatform.seleniumrunner.domain.port.in.GetTestReportUseCase;
import com.qaplatform.seleniumrunner.domain.port.in.StartSeleniumExecutionUseCase;
import com.qaplatform.seleniumrunner.presentation.rest.request.StartExecutionRequest;
import com.qaplatform.seleniumrunner.presentation.rest.response.StartExecutionAcceptedResponse;
import com.qaplatform.seleniumrunner.presentation.rest.response.TestReportWebResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ExecutionAndReportController {

    private final StartSeleniumExecutionUseCase startExecutionUseCase;
    private final GetExecutionStatusUseCase getStatusUseCase;
    private final GetTestReportUseCase getReportUseCase;
    private final ExportTestReportUseCase exportReportUseCase;

    public ExecutionAndReportController(
            StartSeleniumExecutionUseCase startExecutionUseCase,
            GetExecutionStatusUseCase getStatusUseCase,
            GetTestReportUseCase getReportUseCase,
            ExportTestReportUseCase exportReportUseCase) {
        this.startExecutionUseCase = startExecutionUseCase;
        this.getStatusUseCase = getStatusUseCase;
        this.getReportUseCase = getReportUseCase;
        this.exportReportUseCase = exportReportUseCase;
    }

    @PostMapping("/executions")
    public ResponseEntity<StartExecutionAcceptedResponse> launchExecution(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody StartExecutionRequest request) {
        TestReport created = startExecutionUseCase.start(new StartExecutionCommand(
                userId, request.projectId(), request.campaignId(), request.targetUrlOverride(),
                request.selectedScenarioIds(), request.inlineScenarios(),
                request.browserType(), request.headless(),
                request.authConfig(), request.paymentTransactionId()));
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(StartExecutionAcceptedResponse.fromDomain(created));
    }

    @GetMapping("/executions/{executionRunId}/status")
    public ResponseEntity<ExecutionStatusDto> getExecutionStatus(@PathVariable UUID executionRunId) {
        return ResponseEntity.ok(getStatusUseCase.getStatus(executionRunId));
    }

    @GetMapping("/executions/{executionRunId}")
    public ResponseEntity<TestReportWebResponse> getExecutionDetails(@PathVariable UUID executionRunId) {
        return ResponseEntity.ok(
                TestReportWebResponse.fromDomain(getReportUseCase.getReportByExecutionRunId(executionRunId)));
    }

    @GetMapping("/reports/{executionRunId}")
    public ResponseEntity<TestReportWebResponse> getWebReport(@PathVariable UUID executionRunId) {
        return ResponseEntity.ok(
                TestReportWebResponse.fromDomain(getReportUseCase.getReportByExecutionRunId(executionRunId)));
    }

    @GetMapping("/reports/projects/{projectId}")
    public ResponseEntity<List<TestReportWebResponse>> getProjectReports(@PathVariable UUID projectId) {
        return ResponseEntity.ok(getReportUseCase.getReportsByProjectId(projectId).stream()
                .map(TestReportWebResponse::fromDomain)
                .toList());
    }

    @GetMapping("/reports/{executionRunId}/export")
    public ResponseEntity<byte[]> downloadReport(
            @PathVariable UUID executionRunId,
            @RequestParam(defaultValue = "JSON") ExportFormat format) {
        ExportedReportDto exported = exportReportUseCase.export(executionRunId, format);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + exported.fileName() + "\"")
                .contentType(MediaType.parseMediaType(exported.contentType()))
                .body(exported.content());
    }
}
