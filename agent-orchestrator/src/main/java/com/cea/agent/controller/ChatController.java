package com.cea.agent.controller;

import com.cea.agent.agent.AgentService;
import com.cea.agent.dto.ChatRequest;
import com.cea.agent.dto.ChatResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/agent")
@Tag(name = "Agent", description = "Agente conversacional de pós-venda (status de pedido, troca/devolução)")
public class ChatController {

    private final AgentService agentService;

    public ChatController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/chat")
    @Operation(summary = "Envia uma mensagem ao agente e recebe a resposta processada por guardrails")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        var result = agentService.handle(request.sessionId(), request.customerDocument(), request.message());
        return ChatResponse.from(result);
    }
}
