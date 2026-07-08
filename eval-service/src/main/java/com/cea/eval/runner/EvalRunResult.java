package com.cea.eval.runner;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Um "run" de avaliação, versionado por {@code promptVersion}. Comparar dois
 * runs com promptVersion diferente (ex: "v1-baseline" vs "v2-mais-conciso")
 * é o mecanismo de A/B testing de prompt citado na vaga: mesma golden set,
 * prompt diferente, taxa de aprovação diferente.
 */
@Document(collection = "eval_runs")
public class EvalRunResult {

    @Id
    private String id;

    private String promptVersion;
    private LocalDateTime startedAt;
    private int totalCases;
    private int passedCases;
    private double passRate;
    private List<EvalCaseResult> results;

    public EvalRunResult() {
    }

    public EvalRunResult(String promptVersion, LocalDateTime startedAt, List<EvalCaseResult> results) {
        this.promptVersion = promptVersion;
        this.startedAt = startedAt;
        this.results = results;
        this.totalCases = results.size();
        this.passedCases = (int) results.stream().filter(EvalCaseResult::passed).count();
        this.passRate = totalCases == 0 ? 0 : (double) passedCases / totalCases;
    }

    public String getId() { return id; }
    public String getPromptVersion() { return promptVersion; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public int getTotalCases() { return totalCases; }
    public int getPassedCases() { return passedCases; }
    public double getPassRate() { return passRate; }
    public List<EvalCaseResult> getResults() { return results; }
}
