package com.qaplatform.seleniumrunner.application.usecase;

import com.qaplatform.seleniumrunner.application.command.StartExecutionRunCommand;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRun;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRunStatus;
import com.qaplatform.seleniumrunner.domain.model.ScenarioExecution;
import com.qaplatform.seleniumrunner.domain.port.in.StartExecutionRunUseCase;
import com.qaplatform.seleniumrunner.domain.port.out.ExecutionEventPublisherPort;
import com.qaplatform.seleniumrunner.domain.port.out.ExecutionRunRepositoryPort;
import com.qaplatform.seleniumrunner.domain.port.out.ScenarioCatalogClientPort;
import com.qaplatform.seleniumrunner.domain.port.out.SeleniumDriverPort;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class StartExecutionRunService implements StartExecutionRunUseCase {

    private final ScenarioCatalogClientPort catalogClientPort;
    private final SeleniumDriverPort seleniumDriverPort;
    private final ExecutionRunRepositoryPort repositoryPort;
    private final ExecutionEventPublisherPort eventPublisherPort;
    private final Executor executor;

    public StartExecutionRunService(
            ScenarioCatalogClientPort catalogClientPort,
            SeleniumDriverPort seleniumDriverPort,
            ExecutionRunRepositoryPort repositoryPort,
            ExecutionEventPublisherPort eventPublisherPort,
            Executor executor) {
        this.catalogClientPort = catalogClientPort;
        this.seleniumDriverPort = seleniumDriverPort;
        this.repositoryPort = repositoryPort;
        this.eventPublisherPort = eventPublisherPort;
        this.executor = executor;
    }

    @Override
    public ExecutionRun start(StartExecutionRunCommand command) {
        ScenarioCatalogClientPort.CatalogCampaign catalog =
                catalogClientPort.fetchCampaignScenarios(command.campaignId(), command.scenarioIds());

        Instant now = Instant.now();
        ExecutionRun initialRun = new ExecutionRun(
                UUID.randomUUID(),
                command.projectId(),
                command.campaignId(),
                command.userId(),
                catalog.targetUrl(),
                command.browserType(),
                command.headless(),
                ExecutionRunStatus.RUNNING,
                catalog.scenarios().size(),
                0, 0, 0,
                now, null, now,
                List.of());

        ExecutionRun savedRun = repositoryPort.save(initialRun);

        CompletableFuture.runAsync(() -> {
            List<ScenarioExecution> results = seleniumDriverPort.executeScenarios(
                    savedRun.browserType(), savedRun.headless(), catalog.scenarios());
            ExecutionRun completed = repositoryPort.save(savedRun.completedWith(results));
            eventPublisherPort.publishExecutionCompleted(completed);
        }, executor);

        return savedRun;
    }
}
