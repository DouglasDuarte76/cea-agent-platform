package com.cea.eval.judge;

public record JudgeVerdict(boolean passed, double score, String rationale) {
}
