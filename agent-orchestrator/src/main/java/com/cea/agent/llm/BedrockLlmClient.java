package com.cea.agent.llm;

import com.cea.agent.agent.AgentTool;

import java.util.List;

/**
 * Esqueleto da integração real com Amazon Bedrock via Spring AI.
 *
 * Para ativar em produção:
 *  1. Descomentar `spring-ai-bedrock-ai-spring-boot-starter` no pom.xml.
 *  2. Injetar um `ChatClient` (Spring AI) configurado com o modelo desejado
 *     (ex: anthropic.claude-3-5-sonnet via Bedrock) e credenciais AWS via
 *     as variáveis padrão do SDK (IRSA no EKS, instance profile em EC2, etc).
 *  3. Registrar as {@link AgentTool} como `@Tool` do Spring AI, permitindo que
 *     o próprio modelo decida qual invocar (function-calling nativo) em vez
 *     do roteamento textual usado no Mock.
 *  4. Trocar `agent.llm.provider=bedrock` no application.yml / variável de
 *     ambiente — o {@code LlmClientConfig} seleciona esta implementação
 *     automaticamente.
 *
 * Este esqueleto lança exceção deliberadamente: é um ponto de extensão
 * documentado, não uma implementação funcional sem credenciais reais.
 */
public class BedrockLlmClient implements LlmClient {

    private final String modelId;

    public BedrockLlmClient(String modelId) {
        this.modelId = modelId;
    }

    @Override
    public AgentDecision decide(String conversationContext, String userMessage, List<AgentTool> availableTools) {
        throw new UnsupportedOperationException(
                "Integração com Bedrock não configurada neste ambiente de demonstração. "
                + "Ver javadoc desta classe para o passo a passo de ativação.");
    }

    @Override
    public LlmReply composeFinalReply(String conversationContext, String userMessage, AgentTool.ToolResult toolResult) {
        throw new UnsupportedOperationException("Integração com Bedrock não configurada neste ambiente.");
    }

    @Override
    public String modelName() {
        return modelId;
    }
}
