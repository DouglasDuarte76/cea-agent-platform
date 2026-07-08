package com.cea.agent.guardrails;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Mascara padrões de PII (CPF, e-mail) antes de qualquer texto ser logado,
 * persistido em transcript ou publicado no Kafka. Roda tanto na entrada
 * (mensagem do cliente) quanto na saída (resposta do agente).
 */
@Component
public class PiiRedactor {

    private static final Pattern CPF = Pattern.compile("\\b\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}\\b");
    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.-]+");

    public String redact(String text) {
        if (text == null) return null;
        String result = CPF.matcher(text).replaceAll("[CPF-OCULTO]");
        result = EMAIL.matcher(result).replaceAll("[EMAIL-OCULTO]");
        return result;
    }
}
