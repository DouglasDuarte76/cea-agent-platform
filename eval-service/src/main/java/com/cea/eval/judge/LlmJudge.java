package com.cea.eval.judge;

import com.cea.eval.goldenset.GoldenCase;

/**
 * Contrato do "juiz" que avalia se a resposta do agente atende ao caso do
 * golden set. Em produção, a implementação real chamaria um LLM (o mesmo
 * modelo ou um modelo mais forte, ex: "avalie se a resposta abaixo está
 * factualmente correta e completa em relação ao esperado") — o padrão
 * "LLM-as-judge" citado na vaga. Aqui, {@link KeywordLlmJudge} usa um critério
 * determinístico (match de tool chamada + palavras-chave) para que o pipeline
 * de avaliação rode de ponta a ponta sem depender de uma chave de API.
 */
public interface LlmJudge {
    JudgeVerdict evaluate(GoldenCase goldenCase, String actualToolCall, String actualReply);
}
