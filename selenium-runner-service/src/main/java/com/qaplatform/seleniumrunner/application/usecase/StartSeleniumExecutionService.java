package com.qaplatform.seleniumrunner.application.usecase;

import com.qaplatform.seleniumrunner.application.command.StartExecutionCommand;
import com.qaplatform.seleniumrunner.domain.exception.PaymentRequiredException;
import com.qaplatform.seleniumrunner.domain.exception.ScenarioCatalogException;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRunStatus;
import com.qaplatform.seleniumrunner.domain.model.PreAuthConfig;
import com.qaplatform.seleniumrunner.domain.model.ScenarioToExecute;
import com.qaplatform.seleniumrunner.domain.model.TestExecutionResult;
import com.qaplatform.seleniumrunner.domain.model.TestReport;
import com.qaplatform.seleniumrunner.domain.port.in.StartSeleniumExecutionUseCase;
import com.qaplatform.seleniumrunner.domain.port.out.BillingVerificationPort;
import com.qaplatform.seleniumrunner.domain.port.out.ScenarioCatalogPort;
import com.qaplatform.seleniumrunner.domain.port.out.SeleniumWebDriverPort;
import com.qaplatform.seleniumrunner.domain.port.out.TestReportRepositoryPort;
import com.qaplatform.seleniumrunner.domain.service.ReportStatisticsDomainService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class StartSeleniumExecutionService implements StartSeleniumExecutionUseCase {

    private final ScenarioCatalogPort scenarioCatalogPort;
    private final SeleniumWebDriverPort seleniumWebDriverPort;
    private final TestReportRepositoryPort reportRepositoryPort;
    private final BillingVerificationPort billingVerificationPort;
    private final ReportStatisticsDomainService statisticsService;
    private final Executor executionExecutor;
    private final boolean paymentBypassEnabled;

    public StartSeleniumExecutionService(
            ScenarioCatalogPort scenarioCatalogPort,
            SeleniumWebDriverPort seleniumWebDriverPort,
            TestReportRepositoryPort reportRepositoryPort,
            BillingVerificationPort billingVerificationPort,
            ReportStatisticsDomainService statisticsService,
            Executor executionExecutor,
            boolean paymentBypassEnabled) {
        this.scenarioCatalogPort = scenarioCatalogPort;
        this.seleniumWebDriverPort = seleniumWebDriverPort;
        this.reportRepositoryPort = reportRepositoryPort;
        this.billingVerificationPort = billingVerificationPort;
        this.statisticsService = statisticsService;
        this.executionExecutor = executionExecutor;
        this.paymentBypassEnabled = paymentBypassEnabled;
    }

    @Override
    public TestReport start(StartExecutionCommand command) {
        if (!paymentBypassEnabled && !billingVerificationPort.isPaymentVerified(command.paymentTransactionId())) {
            throw new PaymentRequiredException(
                    "Paiement en ligne requis avant le lancement de l'exécution Selenium.");
        }

        String resolvedTargetUrl;
        List<ScenarioToExecute> scenariosToRun;

        if (command.inlineScenarios() != null && !command.inlineScenarios().isEmpty()) {
            resolvedTargetUrl = command.targetUrlOverride();
            scenariosToRun = command.inlineScenarios();
        } else {
            ScenarioCatalogPort.CatalogLoadResult loaded =
                    scenarioCatalogPort.loadCampaignScenarios(command.campaignId(), command.selectedScenarioIds());
            resolvedTargetUrl = (command.targetUrlOverride() != null && !command.targetUrlOverride().isBlank())
                    ? command.targetUrlOverride()
                    : loaded.targetUrl();
            scenariosToRun = loaded.scenarios();
        }

        if (scenariosToRun.isEmpty()) {
            throw new ScenarioCatalogException("Aucun scénario à exécuter pour la campagne " + command.campaignId());
        }
        if (resolvedTargetUrl == null || resolvedTargetUrl.isBlank()) {
            throw new ScenarioCatalogException("L'URL cible d'exécution est introuvable.");
        }

        TestReport initialReport = new TestReport(
                UUID.randomUUID(), UUID.randomUUID(), command.projectId(), command.campaignId(),
                command.userId(), resolvedTargetUrl, command.browserType(), command.headless(),
                ExecutionRunStatus.RUNNING, scenariosToRun.size(),
                0, 0, 0, 0, BigDecimal.ZERO, 0L, null, Instant.now(), null, List.of());

        TestReport savedInitial = reportRepositoryPort.save(initialReport);

        CompletableFuture.runAsync(
                () -> runSequentially(savedInitial, resolvedTargetUrl, scenariosToRun, command.authConfig()),
                executionExecutor);

        return savedInitial;
    }

    private void runSequentially(
            TestReport report, String targetUrl, List<ScenarioToExecute> scenarios, PreAuthConfig authConfig) {
        List<TestExecutionResult> accumulated = new ArrayList<>();
        TestReport currentReport = report;
        SeleniumWebDriverPort.SessionHandle session = null;

        try {
            session = seleniumWebDriverPort.openSession(report.browserType(), report.headless());
            for (ScenarioToExecute scenario : scenarios) {
                TestExecutionResult result = seleniumWebDriverPort.executeScenario(
                        session, targetUrl, scenario, authConfig);
                accumulated.add(result);
                currentReport = statisticsService.applyProgressStatistics(currentReport, accumulated);
                currentReport = reportRepositoryPort.save(currentReport);
            }
            reportRepositoryPort.save(statisticsService.finalizeReportStatistics(currentReport, accumulated));
        } catch (Exception ex) {
            reportRepositoryPort.save(currentReport.failed(ex.getMessage(), accumulated));
        } finally {
            if (session != null) {
                seleniumWebDriverPort.closeSession(session);
            }
        }
    }
}
