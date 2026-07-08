package com.cea.eval.cost;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cost")
@Tag(name = "FinOps", description = "Custo de inferência (tokens) acumulado por modelo e dia")
public class CostController {

    private final DailyModelUsageRepository repository;
    private final double usdPer1kPrompt;
    private final double usdPer1kCompletion;

    public CostController(
            DailyModelUsageRepository repository,
            @Value("${eval.cost.usd-per-1k-prompt-tokens}") double usdPer1kPrompt,
            @Value("${eval.cost.usd-per-1k-completion-tokens}") double usdPer1kCompletion) {
        this.repository = repository;
        this.usdPer1kPrompt = usdPer1kPrompt;
        this.usdPer1kCompletion = usdPer1kCompletion;
    }

    @GetMapping("/summary")
    @Operation(summary = "Resumo diário de uso de tokens e custo estimado por modelo")
    public List<CostSummaryDTO> summary() {
        return repository.findAllByOrderByDateDesc().stream()
                .map(u -> CostSummaryDTO.from(u, usdPer1kPrompt, usdPer1kCompletion))
                .toList();
    }
}
