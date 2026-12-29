package com.qaplatform.seleniumrunner.infrastructure.config;

import com.qaplatform.seleniumrunner.application.usecase.ExportTestReportService;
import com.qaplatform.seleniumrunner.application.usecase.GetExecutionStatusService;
import com.qaplatform.seleniumrunner.application.usecase.GetTestReportService;
import com.qaplatform.seleniumrunner.application.usecase.StartSeleniumExecutionService;
import com.qaplatform.seleniumrunner.domain.port.in.ExportTestReportUseCase;
import com.qaplatform.seleniumrunner.domain.port.in.GetExecutionStatusUseCase;
import com.qaplatform.seleniumrunner.domain.port.in.GetTestReportUseCase;
import com.qaplatform.seleniumrunner.domain.port.in.StartSeleniumExecutionUseCase;
import com.qaplatform.seleniumrunner.domain.port.out.BillingVerificationPort;
import com.qaplatform.seleniumrunner.domain.port.out.ReportExportPort;
import com.qaplatform.seleniumrunner.domain.port.out.ScenarioCatalogPort;
import com.qaplatform.seleniumrunner.domain.port.out.SeleniumWebDriverPort;
import com.qaplatform.seleniumrunner.domain.port.out.TestReportRepositoryPort;
import com.qaplatform.seleniumrunner.domain.service.ReportStatisticsDomainService;
import com.qaplatform.seleniumrunner.infrastructure.adapter.out.selenium.SeleniumProperties;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(SeleniumProperties.class)
public class SeleniumRunnerBeanConfig {

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public Executor seleniumSequentialExecutor() {
        return Executors.newFixedThreadPool(4);
    }

    @Bean
    public ReportStatisticsDomainService reportStatisticsDomainService() {
        return new ReportStatisticsDomainService();
    }

    @Bean
    public StartSeleniumExecutionUseCase startSeleniumExecutionUseCase(
            ScenarioCatalogPort scenarioCatalogPort,
            SeleniumWebDriverPort seleniumWebDriverPort,
            TestReportRepositoryPort reportRepositoryPort,
            BillingVerificationPort billingVerificationPort,
            ReportStatisticsDomainService statisticsService,
            Executor seleniumSequentialExecutor,
            @Value("${platform.billing.payment-bypass-enabled:true}") boolean paymentBypassEnabled) {
        return new StartSeleniumExecutionService(
                scenarioCatalogPort,
                seleniumWebDriverPort,
                reportRepositoryPort,
                billingVerificationPort,
                statisticsService,
                seleniumSequentialExecutor,
                paymentBypassEnabled);
    }

    @Bean
    public GetExecutionStatusUseCase getExecutionStatusUseCase(TestReportRepositoryPort reportRepositoryPort) {
        return new GetExecutionStatusService(reportRepositoryPort);
    }

    @Bean
    public GetTestReportUseCase getTestReportUseCase(TestReportRepositoryPort reportRepositoryPort) {
        return new GetTestReportService(reportRepositoryPort);
    }

    @Bean
    public ExportTestReportUseCase exportTestReportUseCase(
            TestReportRepositoryPort reportRepositoryPort, ReportExportPort reportExportPort) {
        return new ExportTestReportService(reportRepositoryPort, reportExportPort);
    }
}
