package com.qaplatform.aiscenario.infrastructure.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qaplatform.aiscenario.domain.model.AiProvider;
import com.qaplatform.aiscenario.domain.port.out.LlmUsageEventPublisherPort;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaLlmUsagePublisherAdapter implements LlmUsageEventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public KafkaLlmUsagePublisherAdapter(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${platform.kafka.topics.llm-usage}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    @Override
    public void publishPlatformFallbackUsage(
            UUID reservationId,
            String userId,
            UUID projectId,
            UUID campaignId,
            AiProvider aiProvider,
            String modelName,
            long promptTokens,
            long completionTokens) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "reservationId", reservationId != null ? reservationId.toString() : "",
                    "userId", userId,
                    "projectId", projectId.toString(),
                    "campaignId", campaignId.toString(),
                    "aiProvider", aiProvider.name(),
                    "modelName", modelName,
                    "promptTokens", promptTokens,
                    "completionTokens", completionTokens));
            kafkaTemplate.send(topic, campaignId.toString(), payload);
        } catch (Exception ex) {
            throw new IllegalStateException("Erreur de sérialisation de l'événement llm.usage.recorded", ex);
        }
    }
}
