package com.cea.agent.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AgentEventProducer {

    private static final String TOPIC = "agent.events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AgentEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(AgentEvent event) {
        kafkaTemplate.send(TOPIC, event.sessionId(), event);
    }
}
