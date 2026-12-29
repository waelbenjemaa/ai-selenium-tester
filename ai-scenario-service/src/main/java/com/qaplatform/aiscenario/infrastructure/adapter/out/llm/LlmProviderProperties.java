package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "platform.llm")
public record LlmProviderProperties(
        String geminiBaseUrl,
        String geminiApiVersion,
        String openaiBaseUrl,
        String anthropicBaseUrl,
        String anthropicVersion,
        Integer minScenariosPerFeature,
        DefaultModels defaultModels) {

    public record DefaultModels(String gemini, String openai, String anthropic) {}

    public int effectiveMinScenariosPerFeature() {
        return (minScenariosPerFeature != null && minScenariosPerFeature > 0) ? minScenariosPerFeature : 4;
    }

    public String resolveEffectiveModel(AiProvider provider, String requestedModel) {
        String raw = (requestedModel == null || requestedModel.isBlank())
                ? resolveDefaultModel(provider)
                : requestedModel.trim();
        return normalizeModelId(provider, raw);
    }

    public String resolveDefaultModel(AiProvider provider) {
        String configured = defaultModels == null ? null : switch (provider) {
            case GEMINI -> defaultModels.gemini();
            case OPENAI -> defaultModels.openai();
            case ANTHROPIC -> defaultModels.anthropic();
        };
        String fallback = switch (provider) {
            case GEMINI -> "gemini-3.8-flash";
            case OPENAI -> "gpt-4o-mini";
            case ANTHROPIC -> "claude-sonnet-4-5";
        };
        String chosen = (configured != null && !configured.isBlank()) ? configured.trim() : fallback;
        return normalizeModelId(provider, chosen);
    }

    public String normalizeModelId(AiProvider provider, String modelName) {
        if (modelName == null) return resolveDefaultModel(provider);
        String trimmed = modelName.trim();
        if (provider == AiProvider.GEMINI && trimmed.startsWith("models/")) {
            trimmed = trimmed.substring("models/".length());
        }
        return trimmed;
    }

    public String effectiveGeminiBaseUrl() {
        String url = (geminiBaseUrl == null || geminiBaseUrl.isBlank())
                ? "https://generativelanguage.googleapis.com"
                : geminiBaseUrl.trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public String effectiveGeminiApiVersion() {
        String version = (geminiApiVersion == null || geminiApiVersion.isBlank())
                ? "v1beta"
                : geminiApiVersion.trim();
        return version.startsWith("/") ? version.substring(1) : version;
    }

    public String effectiveAnthropicVersion() {
        return (anthropicVersion == null || anthropicVersion.isBlank())
                ? "2023-06-01"
                : anthropicVersion.trim();
    }
}
