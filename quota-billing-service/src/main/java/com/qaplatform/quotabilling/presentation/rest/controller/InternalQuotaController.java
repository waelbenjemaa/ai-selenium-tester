package com.qaplatform.quotabilling.presentation.rest.controller;

import com.qaplatform.quotabilling.application.command.AuthorizeQuotaCommand;
import com.qaplatform.quotabilling.application.dto.QuotaAuthorizationResultDto;
import com.qaplatform.quotabilling.domain.port.in.AuthorizeQuotaUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/internal/quotas")
public class InternalQuotaController {

    private final AuthorizeQuotaUseCase authorizeQuotaUseCase;

    public InternalQuotaController(AuthorizeQuotaUseCase authorizeQuotaUseCase) {
        this.authorizeQuotaUseCase = authorizeQuotaUseCase;
    }

    @PostMapping("/authorize")
    public ResponseEntity<QuotaAuthorizationResultDto> authorize(@Valid @RequestBody AuthorizeRequest request) {
        QuotaAuthorizationResultDto result = authorizeQuotaUseCase.authorize(
                new AuthorizeQuotaCommand(
                        request.userId(),
                        request.projectId(),
                        request.campaignId(),
                        request.aiProvider(),
                        request.modelName(),
                        request.estimatedTokens()));
        return ResponseEntity.ok(result);
    }

    public record AuthorizeRequest(
            @NotBlank String userId,
            @NotNull UUID projectId,
            @NotNull UUID campaignId,
            @NotBlank String aiProvider,
            @NotBlank String modelName,
            @Min(1) long estimatedTokens) {}
}
