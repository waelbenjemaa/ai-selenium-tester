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
public class OpenAiLlmAdapter implements LlmProviderAdapter {

    private final RestClient restClient;
    private final LlmStructuredPromptBuilder promptBuilder;
    private final SecurityScenarioPromptBuilder securityPromptBuilder;
    private final LlmProviderProperties properties;

    public OpenAiLlmAdapter(
            RestClient.Builder builder,
            LlmStructuredPromptBuilder promptBuilder,
            SecurityScenarioPromptBuilder securityPromptBuilder,
            LlmProviderProperties properties) {
        this.restClient = builder.baseUrl(properties.openaiBaseUrl()).build();
        this.promptBuilder = promptBuilder;
        this.securityPromptBuilder = securityPromptBuilder;
        this.properties = properties;
    }

    @Override
    public AiProvider supportedProvider() {
        return AiProvider.OPENAI;
    }

    @Override
    public LlmGenerationResult generate(
            String modelName, String apiKey, String targetUrl, List<CrawledPageContent> crawledPages) {
        String schemaPrompt = promptBuilder.buildSystemInstruction()
                + " Use JSON root key \"pages\" containing pageUrl, pageTitle, pagePath, and features[].";
        return invokePages(modelName, apiKey, schemaPrompt, promptBuilder.buildUserPrompt(targetUrl, crawledPages));
    }

    @Override
    public LlmGenerationResult generateSecurity(
            String modelName, String apiKey, String targetUrl,
            SecurityRequirementLevel securityLevel, List<CrawledPageContent> crawledPages) {
        String schemaPrompt = securityPromptBuilder.buildSystemInstruction(securityLevel)
                + " Use JSON root key \"pages\" containing pageUrl, pageTitle, pagePath, and features[].";
        return invokePages(modelName, apiKey, schemaPrompt,
                securityPromptBuilder.buildUserPrompt(targetUrl, securityLevel, crawledPages));
    }

    @Override
    public RandomTestDataResult generateTestDatasets(
            String modelName, String apiKey, TestScenario scenario,
            List<TestDataCategory> categories, int count) {
        String effectiveModel = properties.resolveEffectiveModel(AiProvider.OPENAI, modelName);
        String systemPrompt = promptBuilder.buildTestDataSystemInstruction()
                + " Root JSON key: {\"datasets\": [{\"datasetName\", \"category\", \"description\", \"expectedOutcome\", \"stepInputs\": [{\"stepOrder\", \"locatorValue\", \"inputData\"}]}]}.";

        JsonNode response = invokeOpenAi(
                effectiveModel, apiKey, systemPrompt,
                promptBuilder.buildTestDataUserPrompt(scenario, categories, count));

        String content = extractContent(response, effectiveModel);
        long promptTokens = response.path("usage").path("prompt_tokens").asLong(0);
        long completionTokens = response.path("usage").path("completion_tokens").asLong(0);
        return new RandomTestDataResult(
                promptBuilder.parseGeneratedDatasets(content), promptTokens, completionTokens);
    }

    private LlmGenerationResult invokePages(
            String modelName, String apiKey, String systemPrompt, String userPrompt) {
        String effectiveModel = properties.resolveEffectiveModel(AiProvider.OPENAI, modelName);
        JsonNode response = invokeOpenAi(effectiveModel, apiKey, systemPrompt, userPrompt);
        String content = extractContent(response, effectiveModel);
        long promptTokens = response.path("usage").path("prompt_tokens").asLong(0);
        long completionTokens = response.path("usage").path("completion_tokens").asLong(0);
        return new LlmGenerationResult(
                promptBuilder.parseStructuredPages(content), promptTokens, completionTokens);
    }

    private JsonNode invokeOpenAi(String effectiveModel, String apiKey, String systemPrompt, String userPrompt) {
        Map<String, Object> body = Map.of(
                "model", effectiveModel,
                "temperature", 0.25,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)));
        try {
            JsonNode response = restClient.post()
                    .uri("/v1/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            if (response == null) throw new LlmIntegrationException("Réponse vide de l'API OpenAI.");
            return response;
        } catch (RestClientResponseException ex) {
            throw new LlmIntegrationException(
                    "Erreur API OpenAI [" + effectiveModel + " / HTTP " + ex.getStatusCode().value() + "] : "
                            + ex.getResponseBodyAsString(), ex);
        } catch (LlmIntegrationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new LlmIntegrationException("Erreur lors de l'appel à l'API OpenAI : " + ex.getMessage(), ex);
        }
    }

    private String extractContent(JsonNode response, String effectiveModel) {
        String content = response.path("choices").path(0).path("message").path("content").asText("");
        if (content.isBlank()) {
            throw new LlmIntegrationException("Aucun contenu JSON généré par OpenAI (" + effectiveModel + ").");
        }
        return content;
    }
}
