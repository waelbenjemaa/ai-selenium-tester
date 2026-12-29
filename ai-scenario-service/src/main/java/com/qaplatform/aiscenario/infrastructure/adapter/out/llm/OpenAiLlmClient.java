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
public class OpenAiLlmClient {

    private final RestClient restClient;
    private final LlmPromptBuilder promptBuilder;

    public OpenAiLlmClient(RestClient.Builder builder, LlmPromptBuilder promptBuilder) {
        this.restClient = builder.baseUrl("https://api.openai.com").build();
        this.promptBuilder = promptBuilder;
    }

    public LlmGenerationResult generate(
            String modelName,
            String apiKey,
            String targetUrl,
            List<CrawledPageContent> crawledPages) {
        Map<String, Object> body = Map.of(
                "model", modelName,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", promptBuilder.buildSystemPrompt()),
                        Map.of("role", "user", "content", promptBuilder.buildUserPrompt(targetUrl, crawledPages))));

        JsonNode response = restClient.post()
                .uri("/v1/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        String content = response.path("choices").path(0).path("message").path("content").asText();
        long promptTokens = response.path("usage").path("prompt_tokens").asLong(0);
        long completionTokens = response.path("usage").path("completion_tokens").asLong(0);
        return new LlmGenerationResult(promptBuilder.parsePagesJson(content), promptTokens, completionTokens);
    }
}
