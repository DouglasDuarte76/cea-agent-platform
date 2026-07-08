package com.cea.agent.llm;

/**
 * Decisão de um turno do agente: ou ele responde diretamente, ou pede a execução
 * de uma ferramenta antes de poder responder (padrão ReAct / function-calling).
 */
public record AgentDecision(
        Type type,
        String toolName,
        String toolArgument,
        String directReply
) {
    public enum Type { TOOL_CALL, DIRECT_REPLY }

    public static AgentDecision toolCall(String toolName, String argument) {
        return new AgentDecision(Type.TOOL_CALL, toolName, argument, null);
    }

    public static AgentDecision reply(String text) {
        return new AgentDecision(Type.DIRECT_REPLY, null, null, text);
    }
}
