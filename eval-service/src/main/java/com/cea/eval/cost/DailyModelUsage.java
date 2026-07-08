package com.cea.eval.cost;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "daily_model_usage")
public class DailyModelUsage {

    @Id
    private String id; // formato: "{data}:{modelName}", ex "2026-07-07:mock-cea-agent-v1"

    private String date;
    private String modelName;
    private long totalPromptTokens;
    private long totalCompletionTokens;
    private long totalConversationTurns;
    private long guardrailFlagCount;

    public DailyModelUsage() {
    }

    public DailyModelUsage(String date, String modelName) {
        this.id = date + ":" + modelName;
        this.date = date;
        this.modelName = modelName;
    }

    public void accumulate(AgentEventPayload event) {
        this.totalPromptTokens += event.promptTokens();
        this.totalCompletionTokens += event.completionTokens();
        this.totalConversationTurns += 1;
        this.guardrailFlagCount += event.guardrailFlags() == null ? 0 : event.guardrailFlags().size();
    }

    public String getId() { return id; }
    public String getDate() { return date; }
    public String getModelName() { return modelName; }
    public long getTotalPromptTokens() { return totalPromptTokens; }
    public long getTotalCompletionTokens() { return totalCompletionTokens; }
    public long getTotalConversationTurns() { return totalConversationTurns; }
    public long getGuardrailFlagCount() { return guardrailFlagCount; }
}
