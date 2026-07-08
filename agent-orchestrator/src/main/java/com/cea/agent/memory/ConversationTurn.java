package com.cea.agent.memory;

import java.time.LocalDateTime;
import java.util.List;

public record ConversationTurn(
        String role,           // "user" | "agent"
        String text,
        String toolCalled,     // null se não houve tool call neste turno
        List<String> guardrailFlags,
        LocalDateTime timestamp
) {
}
