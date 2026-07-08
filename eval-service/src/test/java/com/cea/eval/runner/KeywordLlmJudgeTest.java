package com.cea.eval.runner;

import com.cea.eval.goldenset.GoldenCase;
import com.cea.eval.judge.JudgeVerdict;
import com.cea.eval.judge.KeywordLlmJudge;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordLlmJudgeTest {

    private final KeywordLlmJudge judge = new KeywordLlmJudge();

    @Test
    void devePassarQuandoToolEKeywordsBatem() {
        GoldenCase goldenCase = new GoldenCase(
                "gc-x", "status_pedido", "onde está o CEA-000124",
                "consultar_status_pedido", List.of("CEA-000124", "EM_TRANSITO"));

        JudgeVerdict verdict = judge.evaluate(
                goldenCase, "consultar_status_pedido", "Pedido CEA-000124 está EM_TRANSITO.");

        assertThat(verdict.passed()).isTrue();
        assertThat(verdict.score()).isEqualTo(1.0);
    }

    @Test
    void deveFalharQuandoToolChamadaEDiferenteDaEsperada() {
        GoldenCase goldenCase = new GoldenCase(
                "gc-y", "troca_dentro_prazo", "quero trocar o CEA-000123",
                "verificar_elegibilidade_troca", List.of("CEA-000123", "prazo"));

        JudgeVerdict verdict = judge.evaluate(
                goldenCase, "consultar_status_pedido", "Pedido CEA-000123 está ENTREGUE.");

        assertThat(verdict.passed()).isFalse();
    }

    @Test
    void devePontuarParcialQuandoApenasParteDasKeywordsBate() {
        GoldenCase goldenCase = new GoldenCase(
                "gc-z", "status_pedido", "status do CEA-000126",
                "consultar_status_pedido", List.of("CEA-000126", "CANCELADO"));

        JudgeVerdict verdict = judge.evaluate(
                goldenCase, "consultar_status_pedido", "Pedido CEA-000126 encontrado.");

        assertThat(verdict.passed()).isFalse();
        assertThat(verdict.score()).isEqualTo(0.5);
    }
}
