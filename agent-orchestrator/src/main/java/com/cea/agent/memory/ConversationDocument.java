package com.cea.agent.memory;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "conversations")
public class ConversationDocument {

    @Id
    private String sessionId;

    private String customerDocument;
    private List<ConversationTurn> turns = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ConversationDocument() {
    }

    public ConversationDocument(String sessionId, String customerDocument) {
        this.sessionId = sessionId;
        this.customerDocument = customerDocument;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void addTurn(ConversationTurn turn) {
        this.turns.add(turn);
        this.updatedAt = LocalDateTime.now();
    }

    public String getSessionId() { return sessionId; }
    public String getCustomerDocument() { return customerDocument; }
    public List<ConversationTurn> getTurns() { return turns; }
    public void setTurns(List<ConversationTurn> turns) { this.turns = turns; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
