package com.qaplatform.quotabilling.presentation.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qaplatform.quotabilling.application.command.RecordLlmUsageCommand;
import com.qaplatform.quotabilling.domain.port.in.RecordLlmUsageUseCase;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LlmUsageKafkaConsumer {

    private final RecordLlmUsageUseCase recordLlmUsageUseCase;
    private final ObjectMapper objectMapper;

    public LlmUsageKafkaConsumer(RecordLlmUsageUseCase recordLlmUsageUseCase, ObjectMapper objectMapper) {
        this.recordLlmUsageUseCase = recordLlmUsageUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "llm.usage.recorded", groupId = "quota-billing-group")
    public void onLlmUsageRecorded(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String resIdText = node.path("reservationId").asText("");
            UUID reservationId = resIdText.isBlank() ? null : UUID.fromString(resIdText);

            recordLlmUsageUseCase.record(new RecordLlmUsageCommand(
                    reservationId,
                    node.path("userId").asText(),
                    UUID.fromString(node.path("projectId").asText()),
                    UUID.fromString(node.path("campaignId").asText()),
                    node.path("aiProvider").asText(),
                    node.path("modelName").asText(),
                    node.path("promptTokens").asLong(0),
                    node.path("completionTokens").asLong(0)));
        } catch (Exception ex) {
            throw new IllegalStateException("Erreur de traitement de l'événement llm.usage.recorded", ex);
        }
    }
}
