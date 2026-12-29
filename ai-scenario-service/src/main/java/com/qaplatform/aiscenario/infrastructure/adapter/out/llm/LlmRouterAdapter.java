package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.LlmGenerationResult;
import com.qaplatform.aiscenario.domain.model.RandomTestDataResult;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.port.out.LlmClientPort;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;

public class LlmRouterAdapter implements LlmClientPort {

    private final GeminiLlmClient geminiLlmClient;
    private final OpenAiLlmClient openAiLlmClient;
    private final AnthropicLlmClient anthropicLlmClient;
    private final String defaultGeminiModel;
    private final String defaultOpenAiModel;
    private final String defaultAnthropicModel;

    public LlmRouterAdapter(
            GeminiLlmClient geminiLlmClient,
            OpenAiLlmClient openAiLlmClient,
            AnthropicLlmClient anthropicLlmClient,
            @Value("${platform.llm.gemini.default-model:gemini-3.8-flash}") String defaultGeminiModel,
            @Value("${platform.llm.openai.default-model:gpt-4o-mini}") String defaultOpenAiModel,
            @Value("${platform.llm.anthropic.default-model:claude-sonnet-4-5}") String defaultAnthropicModel) {
        this.geminiLlmClient = geminiLlmClient;
        this.openAiLlmClient = openAiLlmClient;
        this.anthropicLlmClient = anthropicLlmClient;
        this.defaultGeminiModel = defaultGeminiModel;
        this.defaultOpenAiModel = defaultOpenAiModel;
        this.defaultAnthropicModel = defaultAnthropicModel;
    }

    @Override
    public String resolveEffectiveModel(AiProvider provider, String requestedModel) {
        if (requestedModel != null && !requestedModel.isBlank()) {
            return requestedModel.trim();
        }
        if (provider == null) {
            return defaultGeminiModel;
        }
        return switch (provider) {
            case GEMINI -> defaultGeminiModel;
            case OPENAI -> defaultOpenAiModel;
            case ANTHROPIC -> defaultAnthropicModel;
        };
    }

    @Override
    public LlmGenerationResult generateOrganizedScenarios(
            AiProvider provider,
            String modelName,
            String apiKey,
            String targetUrl,
            List<CrawledPageContent> crawledPages) {
        return switch (provider) {
            case GEMINI -> geminiLlmClient.generate(modelName, apiKey, targetUrl, crawledPages);
            case OPENAI -> openAiLlmClient.generate(modelName, apiKey, targetUrl, crawledPages);
            case ANTHROPIC -> anthropicLlmClient.generate(modelName, apiKey, targetUrl, crawledPages);
        };
    }

    @Override
    public LlmGenerationResult generateSecurityScenarios(
            AiProvider provider,
            String modelName,
            String apiKey,
            String targetUrl,
            SecurityRequirementLevel securityLevel,
            List<CrawledPageContent> crawledPages) {
        throw new UnsupportedOperationException(
                "LlmRouterAdapter est conservé pour compatibilité ; utilisez RoutingLlmClientAdapter.");
    }

    @Override
    public RandomTestDataResult generateTestDatasets(
            AiProvider provider,
            String modelName,
            String apiKey,
            TestScenario scenario,
            List<TestDataCategory> categories,
            int count) {
        throw new UnsupportedOperationException(
                "LlmRouterAdapter est conservé pour compatibilité ; utilisez RoutingLlmClientAdapter.");
    }
}