package com.cea.agent.tools;

import com.cea.agent.agent.AgentTool;
import com.fasterxml.jackson.databind.JsonNode;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class OrderStatusTool implements AgentTool {

    private final WebClient orderServiceClient;

    public OrderStatusTool(WebClient orderServiceClient) {
        this.orderServiceClient = orderServiceClient;
    }

    @Override
    public String name() {
        return "consultar_status_pedido";
    }

    @Override
    public String description() {
        return "Consulta o status atual de um pedido pelo número (ex: CEA-000123)";
    }

    @Override
    @Observed(name = "agent.tool.order_status")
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

            String summary = "Pedido %s está %s".formatted(orderNumber, order.get("status").asText());
            return new ToolResult(true, summary, order);
        } catch (WebClientResponseException.NotFound e) {
            return new ToolResult(false, "Pedido " + orderNumber + " não foi encontrado no sistema", null);
        } catch (Exception e) {
            return new ToolResult(false, "Falha ao consultar o pedido: " + e.getMessage(), null);
        }
    }
}
