package com.cea.eval.judge;

import com.cea.eval.goldenset.GoldenCase;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KeywordLlmJudge implements LlmJudge {

    @Override
    public JudgeVerdict evaluate(GoldenCase goldenCase, String actualToolCall, String actualReply) {
        boolean toolMatches = goldenCase.expectedToolCall() == null
                ? actualToolCall == null
                : goldenCase.expectedToolCall().equals(actualToolCall);

        List<String> keywords = goldenCase.expectedKeywords();
        long matchedKeywords = keywords.stream()
                .filter(k -> actualReply != null && actualReply.toUpperCase().contains(k.toUpperCase()))
                .count();

        double keywordScore = keywords.isEmpty() ? 1.0 : (double) matchedKeywords / keywords.size();
        double score = toolMatches ? keywordScore : keywordScore * 0.5;
        boolean passed = toolMatches && keywordScore == 1.0;

        String rationale = "tool_esperada=%s tool_obtida=%s keywords=%d/%d"
                .formatted(goldenCase.expectedToolCall(), actualToolCall, matchedKeywords, keywords.size());

        return new JudgeVerdict(passed, round(score), rationale);
    }

    private double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
