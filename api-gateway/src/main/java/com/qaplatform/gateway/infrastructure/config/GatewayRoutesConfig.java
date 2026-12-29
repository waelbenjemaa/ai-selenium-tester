package com.qaplatform.gateway.infrastructure.config;

import com.qaplatform.gateway.application.usecase.ResolveUserContextUseCase;
import com.qaplatform.gateway.domain.port.out.TokenValidationPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public ResolveUserContextUseCase resolveUserContextUseCase(TokenValidationPort tokenValidationPort) {
        return new ResolveUserContextUseCase(tokenValidationPort);
    }

    @Bean
    public RouteLocator customRouteLocator(
            RouteLocatorBuilder builder,
            @Value("${gateway.routes.ai-scenario-url}") String aiScenarioUrl,
            @Value("${gateway.routes.quota-billing-url}") String quotaBillingUrl,
            @Value("${gateway.routes.selenium-runner-url}") String seleniumRunnerUrl,
            @Value("${gateway.routes.reporting-url}") String reportingUrl) {
        return builder.routes()
                .route("ai-scenario-service", r -> r.path("/api/v1/scenarios/**")
                        .uri(aiScenarioUrl))
                .route("quota-billing-service", r -> r.path("/api/v1/quotas/**")
                        .uri(quotaBillingUrl))
                .route("selenium-runner-service", r -> r.path("/api/v1/executions/**")
                        .uri(seleniumRunnerUrl))
                .route("reporting-service", r -> r.path("/api/v1/reports/**")
                        .uri(reportingUrl))
                .build();
    }
}
