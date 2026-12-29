package com.qaplatform.aiscenario.infrastructure.adapter.out.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.qaplatform.aiscenario.domain.model.CrawledPageContent;
import com.qaplatform.aiscenario.domain.model.LlmGenerationResult;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GeminiLlmClient {

    private final RestClient restClient;
    private final LlmPromptBuilder promptBuilder;

    public GeminiLlmClient(RestClient.Builder builder, LlmPromptBuilder promptBuilder) {
        this.restClient = builder.baseUrl("https://generativelanguage.googleapis.com").build();
        this.promptBuilder = promptBuilder;
    }

    public LlmGenerationResult generate(
            String modelName,
            String apiKey,
            String targetUrl,
            List<CrawledPageContent> crawledPages) {
        String fullPrompt = promptBuilder.buildSystemPrompt() + "\n\n"
                + promptBuilder.buildUserPrompt(targetUrl, crawledPages);

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", fullPrompt)))),
                "generationConfig", Map.of("responseMimeType", "application/json"));

        JsonNode response = restClient.post()
                .uri("/v1beta/models/{model}:generateContent?key={key}", modelName, apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        String content = response.path("candidates").path(0).path("content")
                .path("parts").path(0).path("text").asText();
        long promptTokens = response.path("usageMetadata").path("promptTokenCount").asLong(0);
        long completionTokens = response.path("usageMetadata").path("candidatesTokenCount").asLong(0);
        return new LlmGenerationResult(promptBuilder.parsePagesJson(content), promptTokens, completionTokens);
    }
}
