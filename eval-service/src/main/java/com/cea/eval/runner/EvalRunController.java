package com.cea.eval.runner;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/eval/runs")
@Tag(name = "Evaluation", description = "Golden sets, regressão de comportamento e A/B de prompts dos agentes")
public class EvalRunController {

    private final EvalRunner evalRunner;
    private final EvalRunRepository repository;

    public EvalRunController(EvalRunner evalRunner, EvalRunRepository repository) {
        this.evalRunner = evalRunner;
        this.repository = repository;
    }

    @PostMapping
    @Operation(summary = "Executa o golden set completo contra o agent-orchestrator e salva o resultado")
    public EvalRunResult trigger(@RequestBody Map<String, String> body) {
        String promptVersion = body.getOrDefault("promptVersion", "sem-versao");
        return evalRunner.run(promptVersion);
    }

    @GetMapping
    @Operation(summary = "Lista os runs de avaliação, mais recentes primeiro")
    public List<EvalRunResult> list() {
        return repository.findAllByOrderByStartedAtDesc();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um run de avaliação, caso a caso")
    public EvalRunResult detail(@PathVariable String id) {
        return repository.findById(id).orElseThrow();
    }
}
