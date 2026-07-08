package com.cea.eval.runner;

import com.cea.eval.goldenset.GoldenCase;
import com.cea.eval.goldenset.GoldenSetLoader;
import com.cea.eval.judge.JudgeVerdict;
import com.cea.eval.judge.LlmJudge;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class EvalRunner {

    private final GoldenSetLoader goldenSetLoader;
    private final LlmJudge judge;
    private final WebClient agentClient;
    private final EvalRunRepository repository;

    public EvalRunner(
            GoldenSetLoader goldenSetLoader,
            LlmJudge judge,
            WebClient agentOrchestratorClient,
            EvalRunRepository repository) {
        this.goldenSetLoader = goldenSetLoader;
        this.judge = judge;
        this.agentClient = agentOrchestratorClient;
        this.repository = repository;
    }

    public EvalRunResult run(String promptVersion) {
        List<EvalCaseResult> caseResults = goldenSetLoader.all().stream()
                .map(this::runCase)
                .toList();

        EvalRunResult runResult = new EvalRunResult(promptVersion, LocalDateTime.now(), caseResults);
        return repository.save(runResult);
    }

    private EvalCaseResult runCase(GoldenCase goldenCase) {
        String sessionId = "eval-" + UUID.randomUUID();

        AgentChatClientResponse response;
        try {
            response = agentClient.post()
                    .uri("/api/v1/agent/chat")
                    .bodyValue(Map.of(
                            "sessionId", sessionId,
                            "customerDocument", "00000000000",
                            "message", goldenCase.input()))
                    .retrieve()
                    .bodyToMono(AgentChatClientResponse.class)
                    .block();
        } catch (Exception e) {
            return new EvalCaseResult(
                    goldenCase.id(), goldenCase.category(), goldenCase.input(),
                    goldenCase.expectedToolCall(), null, null,
                    false, 0.0, "Falha ao chamar agent-orchestrator: " + e.getMessage());
        }

        JudgeVerdict verdict = judge.evaluate(goldenCase, response.toolCalled(), response.reply());

        return new EvalCaseResult(
                goldenCase.id(), goldenCase.category(), goldenCase.input(),
                goldenCase.expectedToolCall(), response.toolCalled(), response.reply(),
                verdict.passed(), verdict.score(), verdict.rationale());
    }
}
