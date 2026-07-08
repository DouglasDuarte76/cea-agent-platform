package com.cea.eval.cost;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record CostSummaryDTO(
        String date,
        String modelName,
        long promptTokens,
        long completionTokens,
        long conversationTurns,
        long guardrailFlagCount,
        BigDecimal estimatedCostUsd
) {
    public static CostSummaryDTO from(DailyModelUsage usage, double usdPer1kPrompt, double usdPer1kCompletion) {
        BigDecimal cost = BigDecimal.valueOf(usage.getTotalPromptTokens() / 1000.0 * usdPer1kPrompt)
                .add(BigDecimal.valueOf(usage.getTotalCompletionTokens() / 1000.0 * usdPer1kCompletion))
                .setScale(4, RoundingMode.HALF_UP);

        return new CostSummaryDTO(
                usage.getDate(), usage.getModelName(),
                usage.getTotalPromptTokens(), usage.getTotalCompletionTokens(),
                usage.getTotalConversationTurns(), usage.getGuardrailFlagCount(),
                cost);
    }
}
