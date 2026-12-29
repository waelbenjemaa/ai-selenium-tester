package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.qaplatform.aiscenario.domain.exception.InvalidAiConfigurationException;
import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.LlmGenerationResult;
import com.qaplatform.aiscenario.domain.model.RandomTestDataResult;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import com.qaplatform.aiscenario.domain.port.out.LlmClientPort;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class RoutingLlmClientAdapter implements LlmClientPort {

    private final Map<AiProvider, LlmProviderAdapter> adaptersByProvider;
    private final LlmProviderProperties properties;

    public RoutingLlmClientAdapter(
            List<LlmProviderAdapter> adapters,
            LlmProviderProperties properties) {
        this.adaptersByProvider = adapters.stream()
                .collect(Collectors.toUnmodifiableMap(LlmProviderAdapter::supportedProvider, Function.identity()));
        this.properties = properties;
    }

    @Override
    public String resolveEffectiveModel(AiProvider provider, String requestedModel) {
        return properties.resolveEffectiveModel(provider, requestedModel);
    }

    @Override
    public LlmGenerationResult generateOrganizedScenarios(
            AiProvider provider, String modelName, String apiKey,
            String targetUrl, List<CrawledPageContent> crawledPages) {
        LlmProviderAdapter adapter = getAdapter(provider);
        return adapter.generate(properties.resolveEffectiveModel(provider, modelName), apiKey, targetUrl, crawledPages);
    }

    @Override
    public LlmGenerationResult generateSecurityScenarios(
            AiProvider provider, String modelName, String apiKey,
            String targetUrl, SecurityRequirementLevel securityLevel, List<CrawledPageContent> crawledPages) {
        LlmProviderAdapter adapter = getAdapter(provider);
        return adapter.generateSecurity(
                properties.resolveEffectiveModel(provider, modelName), apiKey, targetUrl, securityLevel, crawledPages);
    }

    @Override
    public RandomTestDataResult generateTestDatasets(
            AiProvider provider, String modelName, String apiKey,
            TestScenario scenario, List<TestDataCategory> categories, int count) {
        LlmProviderAdapter adapter = getAdapter(provider);
        return adapter.generateTestDatasets(
                properties.resolveEffectiveModel(provider, modelName), apiKey, scenario, categories, count);
    }

    private LlmProviderAdapter getAdapter(AiProvider provider) {
        LlmProviderAdapter adapter = adaptersByProvider.get(provider);
        if (adapter == null) {
            throw new InvalidAiConfigurationException("Fournisseur IA non supporté : " + provider);
        }
        return adapter;
    }
}
