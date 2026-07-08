package com.cea.agent.guardrails;

import com.cea.agent.agent.AgentTool;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Camada de segurança que roda em toda resposta do agente ANTES dela chegar
 * ao cliente. Isolar isso do LlmClient é deliberado: guardrails não devem
 * confiar no próprio modelo que estão auditando.
 */
@Service
public class GuardrailService {

    private final PiiRedactor piiRedactor;

    public GuardrailService(PiiRedactor piiRedactor) {
        this.piiRedactor = piiRedactor;
    }

    public GuardrailOutcome apply(String candidateReply, AgentTool.ToolResult toolResult) {
        Set<GuardrailFlag> flags = EnumSet.noneOf(GuardrailFlag.class);
        List<String> notes = new ArrayList<>();

        String redacted = piiRedactor.redact(candidateReply);
        if (!redacted.equals(candidateReply)) {
            flags.add(GuardrailFlag.PII_REDACTED);
            notes.add("PII detectada e mascarada na resposta");
        }

        // Anti-alucinação simples: se uma ferramenta foi chamada e teve sucesso,
        // a resposta final PRECISA conter algum dado que vem do resultado da ferramenta
        // (ex: o próprio número do pedido ou o status). Caso contrário, o modelo pode
        // estar "inventando" em cima do resultado real — sinalizamos para revisão.
        if (toolResult != null && toolResult.success()) {
            boolean groundedInToolResult = containsAnyToken(redacted, toolResult.summary());
            if (!groundedInToolResult) {
                flags.add(GuardrailFlag.HALLUCINATION_RISK);
                notes.add("Resposta não parece ancorada no resultado da ferramenta chamada");
            }
        }

        if (toolResult != null && !toolResult.success()) {
            flags.add(GuardrailFlag.LOW_CONFIDENCE_TOOL_RESULT);
        }

        return new GuardrailOutcome(redacted, flags, notes);
    }

    private boolean containsAnyToken(String reply, String toolSummary) {
        if (toolSummary == null) return true;
        String[] tokens = toolSummary.split("\\s+");
        for (String token : tokens) {
            if (token.length() > 4 && reply.toUpperCase().contains(token.toUpperCase())) {
                return true;
            }
        }
        return false;
    }

    public record GuardrailOutcome(String finalText, Set<GuardrailFlag> flags, List<String> notes) {
    }
}
