package com.cea.eval.goldenset;

import java.util.List;

public record GoldenCase(
        String id,
        String category,
        String input,
        String expectedToolCall,
        List<String> expectedKeywords
) {
}
