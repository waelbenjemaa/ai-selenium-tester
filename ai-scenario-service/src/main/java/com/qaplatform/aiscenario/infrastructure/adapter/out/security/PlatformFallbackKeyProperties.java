package com.qaplatform.aiscenario.infrastructure.adapter.out.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "platform.llm.fallback-keys")
public record PlatformFallbackKeyProperties(
        String gemini,
        String openai,
        String anthropic) {

    @Override
    public String toString() {
        return "PlatformFallbackKeyProperties[gemini=***MASKED***, openai=***MASKED***, anthropic=***MASKED***}";
    }
}
