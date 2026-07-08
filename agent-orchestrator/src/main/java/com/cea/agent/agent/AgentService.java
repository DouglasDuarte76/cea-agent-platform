package com.cea.agent.agent;

import com.cea.agent.cache.SessionCacheService;
import com.cea.agent.guardrails.GuardrailService;
import com.cea.agent.llm.AgentDecision;
import com.cea.agent.llm.LlmClient;
import com.cea.agent.memory.ConversationDocument;
import com.cea.agent.memory.ConversationRepository;
import com.cea.agent.memory.ConversationTurn;
import com.cea.agent.messaging.AgentEvent;
import com.cea.agent.messaging.AgentEventProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AgentService {

    private final LlmClient llmClient;
    private final List<AgentTool> tools;
    private final GuardrailService guardrailService;
    private final SessionCacheService sessionCacheService;
    private final ConversationRepository conversationRepository;
    private final AgentEventProducer eventProducer;
    private final int maxTurnsInContext;

    private final Map<String, AgentTool> toolsByName;

    public AgentService(
            LlmClient llmClient,
            List<AgentTool> tools,
            GuardrailService guardrailService,
            SessionCacheService sessionCacheService,
            ConversationRepository conversationRepository,
            AgentEventProducer eventProducer,
            @Value("${agent.session.max-turns-in-context:8}") int maxTurnsInContext) {
        this.llmClient = llmClient;
        this.tools = tools;
        this.guardrailService = guardrailService;
        this.sessionCacheService = sessionCacheService;
        this.conversationRepository = conversationRepository;
        this.eventProducer = eventProducer;
        this.maxTurnsInContext = maxTurnsInContext;
        this.toolsByName = tools.stream().collect(Collectors.toMap(AgentTool::name, Function.identity()));
    }

    public AgentTurnResult handle(String sessionId, String customerDocument, String userMessage) {
        long startedAt = System.currentTimeMillis();

        String context = sessionCacheService.getContext(sessionId);

        AgentDecision decision = llmClient.decide(context, userMessage, tools);

        String toolCalled = null;
        AgentTool.ToolResult toolResult = null;
        String replyText;
        int promptTokens;
        int completionTokens;

        if (decision.type() == AgentDecision.Type.TOOL_CALL) {
            AgentTool tool = toolsByName.get(decision.toolName());
            toolCalled = decision.toolName();
            toolResult = tool.execute(customerDocument, decision.toolArgument());

            LlmClient.LlmReply llmReply = llmClient.composeFinalReply(context, userMessage, toolResult);
            replyText = llmReply.text();
            promptTokens = llmReply.promptTokens();
            completionTokens = llmReply.completionTokens();
        } else {
            replyText = decision.directReply();
            promptTokens = 0;
            completionTokens = 0;
        }

        GuardrailService.GuardrailOutcome guardrailOutcome = guardrailService.apply(replyText, toolResult);

        persistTurn(sessionId, customerDocument, userMessage, guardrailOutcome, toolCalled);
        sessionCacheService.appendToContext(
                sessionId,
                "cliente: " + userMessage + " | agente: " + guardrailOutcome.finalText(),
                maxTurnsInContext);

        long latencyMs = System.currentTimeMillis() - startedAt;

        eventProducer.publish(new AgentEvent(
                sessionId,
                customerDocument,
                llmClient.modelName(),
                toolCalled,
                guardrailOutcome.flags().stream().map(Enum::name).toList(),
                promptTokens,
                completionTokens,
                latencyMs,
                LocalDateTime.now()
        ));

        return new AgentTurnResult(
                guardrailOutcome.finalText(),
                toolCalled,
                guardrailOutcome.flags().stream().map(Enum::name).toList(),
                latencyMs);
    }

    private void persistTurn(
            String sessionId, String customerDocument, String userMessage,
            GuardrailService.GuardrailOutcome outcome, String toolCalled) {

        ConversationDocument conversation = conversationRepository.findById(sessionId)
                .orElseGet(() -> new ConversationDocument(sessionId, customerDocument));

        conversation.addTurn(new ConversationTurn("user", userMessage, null, List.of(), LocalDateTime.now()));
        conversation.addTurn(new ConversationTurn(
                "agent", outcome.finalText(), toolCalled,
                outcome.flags().stream().map(Enum::name).toList(), LocalDateTime.now()));

        conversationRepository.save(conversation);
    }

    public record AgentTurnResult(String reply, String toolCalled, List<String> guardrailFlags, long latencyMs) {
    }
}
