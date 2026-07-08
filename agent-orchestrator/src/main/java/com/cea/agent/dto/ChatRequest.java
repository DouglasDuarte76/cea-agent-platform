package com.cea.agent.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        @NotBlank String sessionId,
        @NotBlank String customerDocument,
        @NotBlank String message
) {
}
