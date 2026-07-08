package com.cea.agent.llm;

import com.cea.agent.agent.AgentTool;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Roteador determinístico que imita o comportamento de function-calling de um
 * LLM real para os fins desta demonstração: identifica intenção e número de
 * pedido por padrão textual, ao invés de uma chamada de modelo de fato.
 *
 * Isto NÃO substitui um LLM em produção — é o ponto onde normalmente entraria
 * `ChatClient` do Spring AI com um prompt de sistema + tools registradas.
 * A interface {@link LlmClient} é o contrato estável; troque a implementação,
 * não os consumidores dela.
 */
public class MockLlmClient implements LlmClient {

    private static final Pattern ORDER_NUMBER = Pattern.compile("CEA-\\d{6}", Pattern.CASE_INSENSITIVE);
    private static final List<String> RETURN_KEYWORDS = List.of("troca", "trocar", "devolu", "devolver", "reembolso");
    private static final List<String> STATUS_KEYWORDS = List.of("status", "pedido", "onde est", "rastre", "chegou");

    @Override
    public AgentDecision decide(String conversationContext, String userMessage, List<AgentTool> availableTools) {
        String normalized = userMessage.toLowerCase();
        Matcher matcher = ORDER_NUMBER.matcher(userMessage.toUpperCase());

        if (!matcher.find()) {
            return AgentDecision.reply(
                    "Posso ajudar com status de pedidos e elegibilidade de troca/devolução. "
                    + "Pode me informar o número do pedido? (formato CEA-000000)");
        }

        String orderNumber = matcher.group();

        boolean isReturnIntent = RETURN_KEYWORDS.stream().anyMatch(normalized::contains);
        if (isReturnIntent) {
            return AgentDecision.toolCall("verificar_elegibilidade_troca", orderNumber);
        }

        return AgentDecision.toolCall("consultar_status_pedido", orderNumber);
    }

    @Override
    public LlmReply composeFinalReply(String conversationContext, String userMessage, AgentTool.ToolResult toolResult) {
        String text = toolResult.success()
                ? toolResult.summary() + "."
                : "Não consegui confirmar isso: " + toolResult.summary() + ". Pode revisar o número do pedido?";

        int promptTokens = estimateTokens(conversationContext) + estimateTokens(userMessage);
        int completionTokens = estimateTokens(text);
        return new LlmReply(text, promptTokens, completionTokens);
    }

    @Override
    public String modelName() {
        return "mock-cea-agent-v1";
    }

    private int estimateTokens(String text) {
        if (text == null || text.isBlank()) return 0;
        return Math.max(1, text.length() / 4);
    }
}
