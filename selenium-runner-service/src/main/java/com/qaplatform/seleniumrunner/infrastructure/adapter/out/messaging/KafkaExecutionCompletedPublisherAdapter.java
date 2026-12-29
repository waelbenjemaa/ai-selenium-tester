package com.qaplatform.seleniumrunner.infrastructure.adapter.out.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qaplatform.seleniumrunner.domain.model.ExecutionRun;
import com.qaplatform.seleniumrunner.domain.port.out.ExecutionEventPublisherPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaExecutionCompletedPublisherAdapter implements ExecutionEventPublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public KafkaExecutionCompletedPublisherAdapter(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${platform.kafka.topics.execution-completed}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    @Override
    public void publishExecutionCompleted(ExecutionRun completedRun) {
        try {
            String payload = objectMapper.writeValueAsString(completedRun);
            kafkaTemplate.send(topic, completedRun.id().toString(), payload);
        } catch (Exception ex) {
            throw new IllegalStateException("Erreur de publication execution.run.completed", ex);
        }
    }
}
