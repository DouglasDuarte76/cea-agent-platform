package com.cea.agent.agent;

/**
 * Contrato de uma ferramenta que o agente pode invocar.
 * Corresponde ao conceito de "function calling" de um LLM real (Bedrock Agents,
 * Spring AI @Tool, OpenAI functions): o modelo decide QUAL ferramenta chamar e
 * COM QUE parâmetros; o orquestrador apenas executa e devolve o resultado.
 */
public interface AgentTool {
    String name();
    String description();
    ToolResult execute(String customerDocument, String rawArgument);

    record ToolResult(boolean success, String summary, Object payload) {
    }
}
