package com.cea.eval.cost;

import java.time.LocalDateTime;
import java.util.List;

/** Espelha com.cea.agent.messaging.AgentEvent do agent-orchestrator (contrato via tópico Kafka). */
public record AgentEventPayload(
        String sessionId,
        String customerDocument,
        String modelName,
        String toolCalled,
        List<String> guardrailFlags,
        int promptTokens,
        int completionTokens,
        long latencyMs,
        LocalDateTime timestamp
) {
}
