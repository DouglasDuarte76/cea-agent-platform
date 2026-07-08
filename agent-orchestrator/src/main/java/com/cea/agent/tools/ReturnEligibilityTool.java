package com.cea.agent.tools;

import com.cea.agent.agent.AgentTool;
import com.fasterxml.jackson.databind.JsonNode;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class ReturnEligibilityTool implements AgentTool {

    private final WebClient orderServiceClient;

    public ReturnEligibilityTool(WebClient orderServiceClient) {
        this.orderServiceClient = orderServiceClient;
    }

    @Override
    public String name() {
        return "verificar_elegibilidade_troca";
    }

    @Override
    public String description() {
        return "Verifica se um pedido ainda está dentro do prazo de troca/devolução (30 dias após entrega)";
    }

    @Override
    @Observed(name = "agent.tool.return_eligibility")
    public ToolResult execute(String customerDocument, String orderNumber) {
        try {
            JsonNode order = orderServiceClient.get()
                    .uri("/api/v1/orders/{orderNumber}", orderNumber)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (order == null) {
                return new ToolResult(false, "Pedido não encontrado", null);
            }

            boolean eligible = order.get("returnEligible").asBoolean();
            String summary = eligible
                    ? "Pedido %s está dentro do prazo de troca/devolução".formatted(orderNumber)
                    : "Pedido %s NÃO está mais elegível para troca/devolução".formatted(orderNumber);
            return new ToolResult(true, summary, order);
        } catch (WebClientResponseException.NotFound e) {
            return new ToolResult(false, "Pedido " + orderNumber + " não foi encontrado no sistema", null);
        } catch (Exception e) {
            return new ToolResult(false, "Falha ao verificar elegibilidade: " + e.getMessage(), null);
        }
    }
}
