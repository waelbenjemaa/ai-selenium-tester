package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.qaplatform.aiscenario.domain.exception.LlmIntegrationException;
import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.LlmGenerationResult;
import com.qaplatform.aiscenario.domain.model.RandomTestDataResult;
import com.qaplatform.aiscenario.domain.model.SecurityRequirementLevel;
import com.qaplatform.aiscenario.domain.model.TestDataCategory;
import com.qaplatform.aiscenario.domain.model.TestScenario;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class GeminiLlmAdapter implements LlmProviderAdapter {

    private final RestClient restClient;
    private final LlmStructuredPromptBuilder promptBuilder;
    private final SecurityScenarioPromptBuilder securityPromptBuilder;
    private final LlmProviderProperties properties;

    public GeminiLlmAdapter(
            RestClient.Builder builder,
            LlmStructuredPromptBuilder promptBuilder,
            SecurityScenarioPromptBuilder securityPromptBuilder,
            LlmProviderProperties properties) {
        this.restClient = builder.baseUrl(properties.effectiveGeminiBaseUrl()).build();
        this.promptBuilder = promptBuilder;
        this.securityPromptBuilder = securityPromptBuilder;
        this.properties = properties;
    }

    @Override
    public AiProvider supportedProvider() {
        return AiProvider.GEMINI;
    }

    @Override
    public LlmGenerationResult generate(
            String modelName, String apiKey, String targetUrl, List<CrawledPageContent> crawledPages) {
        return invokePagesGeneration(
                modelName, apiKey,
                promptBuilder.buildSystemInstruction(),
                promptBuilder.buildUserPrompt(targetUrl, crawledPages));
    }

    @Override
    public LlmGenerationResult generateSecurity(
            String modelName, String apiKey, String targetUrl,
            SecurityRequirementLevel securityLevel, List<CrawledPageContent> crawledPages) {
        return invokePagesGeneration(
                modelName, apiKey,
                securityPromptBuilder.buildSystemInstruction(securityLevel),
                securityPromptBuilder.buildUserPrompt(targetUrl, securityLevel, crawledPages));
    }

    @Override
    public RandomTestDataResult generateTestDatasets(
            String modelName, String apiKey, TestScenario scenario,
            List<TestDataCategory> categories, int count) {
        String effectiveModel = properties.resolveEffectiveModel(AiProvider.GEMINI, modelName);

        Map<String, Object> requestBody = Map.of(
                "systemInstruction", Map.of(
                        "parts", List.of(Map.of("text", promptBuilder.buildTestDataSystemInstruction()))),
                "contents", Map.of(
                        "parts", List.of(Map.of("text", promptBuilder.buildTestDataUserPrompt(scenario, categories, count)))),
                "generationConfig", Map.of(
                        "maxOutputTokens", 4096,
                        "responseMimeType", "application/json",
                        "responseSchema", promptBuilder.buildGeminiTestDataResponseSchema()));

        JsonNode response = invokeGemini(effectiveModel, apiKey, requestBody);
        String jsonText = extractText(response, effectiveModel);
        long promptTokens = response.path("usageMetadata").path("promptTokenCount").asLong(0);
        long completionTokens = response.path("usageMetadata").path("candidatesTokenCount").asLong(0);

        return new RandomTestDataResult(
                promptBuilder.parseGeneratedDatasets(jsonText), promptTokens, completionTokens);
    }

    private LlmGenerationResult invokePagesGeneration(
            String modelName, String apiKey, String systemInstruction, String userPrompt) {
        String effectiveModel = properties.resolveEffectiveModel(AiProvider.GEMINI, modelName);

        Map<String, Object> requestBody = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemInstruction))),
                "contents", List.of(Map.of("parts", List.of(Map.of("text", userPrompt)))),
                "generationConfig", Map.of(
                        "maxOutputTokens", 16384,
                        "responseMimeType", "application/json",
                        "responseSchema", promptBuilder.buildGeminiResponseSchema()));

        JsonNode response = invokeGemini(effectiveModel, apiKey, requestBody);
        String jsonText = extractText(response, effectiveModel);
        long promptTokens = response.path("usageMetadata").path("promptTokenCount").asLong(0);
        long completionTokens = response.path("usageMetadata").path("candidatesTokenCount").asLong(0);

        return new LlmGenerationResult(
                promptBuilder.parseStructuredPages(jsonText), promptTokens, completionTokens);
    }

    private JsonNode invokeGemini(String effectiveModel, String apiKey, Map<String, Object> requestBody) {
        try {
            JsonNode response = restClient.post()
                    .uri("/{version}/models/{model}:generateContent",
                            properties.effectiveGeminiApiVersion(), effectiveModel)
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null) {
                throw new LlmIntegrationException("Réponse vide de l'API Gemini.");
            }
            return response;
        } catch (RestClientResponseException ex) {
            throw new LlmIntegrationException(
                    "Erreur API Gemini [" + effectiveModel + " / HTTP " + ex.getStatusCode().value() + "] : "
                            + ex.getResponseBodyAsString(), ex);
        } catch (LlmIntegrationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new LlmIntegrationException("Erreur lors de l'appel à l'API Gemini : " + ex.getMessage(), ex);
        }
    }

    private String extractText(JsonNode response, String effectiveModel) {
        String jsonText = response.path("candidates").path(0).path("content")
                .path("parts").path(0).path("text").asText("");
        if (jsonText.isBlank()) {
            throw new LlmIntegrationException("Aucun contenu JSON généré par Gemini (" + effectiveModel + ").");
        }
        return jsonText;
    }
}
