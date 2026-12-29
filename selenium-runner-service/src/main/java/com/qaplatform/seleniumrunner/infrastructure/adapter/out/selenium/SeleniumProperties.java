package com.qaplatform.seleniumrunner.infrastructure.adapter.out.selenium;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "platform.selenium")
public record SeleniumProperties(
        String remoteUrl,
        long implicitWaitSeconds,
        long explicitWaitSeconds,
        long pageLoadTimeoutSeconds) {}
