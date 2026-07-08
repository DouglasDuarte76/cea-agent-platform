package com.cea.agent.messaging;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Evento publicado a cada turno do agente. Consumido pelo eval-service para
 * two propósitos: (1) FinOps — acumular custo de tokens por modelo/dia;
 * (2) avaliação online — amostrar conversas reais para o golden set evoluir.
 */
public record AgentEvent(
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
