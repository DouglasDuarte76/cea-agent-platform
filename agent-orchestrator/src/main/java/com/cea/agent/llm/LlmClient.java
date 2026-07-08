package com.cea.agent.llm;

import com.cea.agent.agent.AgentTool;

import java.util.List;

/**
 * Abstração do provedor de linguagem. Esta é a fronteira que permite trocar o
 * "cérebro" do agente sem tocar em orquestração, guardrails, memória ou eventos.
 *
 * Implementações:
 *  - {@link MockLlmClient}: roteador determinístico local, ativo por padrão
 *    (profile "mock") — permite rodar e demonstrar o pipeline completo sem
 *    depender de credenciais de nuvem.
 *  - {@link BedrockLlmClient}: integração real via Spring AI + Amazon Bedrock
 *    (esqueleto documentado, ativado trocando `agent.llm.provider=bedrock` e
 *    habilitando a dependência comentada no pom.xml).
 */
public interface LlmClient {

    AgentDecision decide(String conversationContext, String userMessage, List<AgentTool> availableTools);

    /**
     * Segunda chamada ao modelo, agora com o resultado da ferramenta em mãos,
     * para produzir a resposta final em linguagem natural.
     */
    LlmReply composeFinalReply(String conversationContext, String userMessage, AgentTool.ToolResult toolResult);

    record LlmReply(String text, int promptTokens, int completionTokens) {
    }

    String modelName();
}
