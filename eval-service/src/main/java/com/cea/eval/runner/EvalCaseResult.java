package com.cea.eval.runner;

public record EvalCaseResult(
        String caseId,
        String category,
        String input,
        String expectedToolCall,
        String actualToolCall,
        String actualReply,
        boolean passed,
        double score,
        String rationale
) {
}
