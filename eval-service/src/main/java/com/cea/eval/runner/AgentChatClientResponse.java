package com.cea.eval.runner;

import java.util.List;

/** Espelha o corpo de resposta de POST /api/v1/agent/chat do agent-orchestrator. */
public record AgentChatClientResponse(
        String reply,
        String toolCalled,
        List<String> guardrailFlags,
        long latencyMs
) {
}
