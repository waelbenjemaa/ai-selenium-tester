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
public class AnthropicLlmClient {

    private final RestClient restClient;
    private final LlmPromptBuilder promptBuilder;

    public AnthropicLlmClient(RestClient.Builder builder, LlmPromptBuilder promptBuilder) {
        this.restClient = builder.baseUrl("https://api.anthropic.com").build();
        this.promptBuilder = promptBuilder;
    }

    public LlmGenerationResult generate(
            String modelName,
            String apiKey,
            String targetUrl,
            List<CrawledPageContent> crawledPages) {
        Map<String, Object> body = Map.of(
                "model", modelName,
                "max_tokens", 4096,
                "system", promptBuilder.buildSystemPrompt(),
                "messages", List.of(
                        Map.of("role", "user", "content", promptBuilder.buildUserPrompt(targetUrl, crawledPages))));

        JsonNode response = restClient.post()
                .uri("/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        String content = response.path("content").path(0).path("text").asText();
        long promptTokens = response.path("usage").path("input_tokens").asLong(0);
        long completionTokens = response.path("usage").path("output_tokens").asLong(0);
        return new LlmGenerationResult(promptBuilder.parsePagesJson(content), promptTokens, completionTokens);
    }
}
