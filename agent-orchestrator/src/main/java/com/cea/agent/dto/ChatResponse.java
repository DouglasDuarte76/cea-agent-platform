package com.cea.agent.dto;

import com.cea.agent.agent.AgentService;

import java.util.List;

public record ChatResponse(
        String reply,
        String toolCalled,
        List<String> guardrailFlags,
        long latencyMs
) {
    public static ChatResponse from(AgentService.AgentTurnResult result) {
        return new ChatResponse(result.reply(), result.toolCalled(), result.guardrailFlags(), result.latencyMs());
    }
}
