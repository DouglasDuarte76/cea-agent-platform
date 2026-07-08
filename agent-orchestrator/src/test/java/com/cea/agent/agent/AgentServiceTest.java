package com.cea.agent.agent;

import com.cea.agent.cache.SessionCacheService;
import com.cea.agent.guardrails.GuardrailService;
import com.cea.agent.guardrails.PiiRedactor;
import com.cea.agent.llm.LlmClient;
import com.cea.agent.llm.MockLlmClient;
import com.cea.agent.memory.ConversationDocument;
import com.cea.agent.memory.ConversationRepository;
import com.cea.agent.messaging.AgentEventProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AgentServiceTest {

    private ConversationRepository conversationRepository;
    private AgentEventProducer eventProducer;
    private SessionCacheService sessionCacheService;
    private AgentTool orderStatusTool;
    private AgentService agentService;

    @BeforeEach
    void setUp() {
        conversationRepository = mock(ConversationRepository.class);
        when(conversationRepository.findById(any())).thenReturn(Optional.empty());
        when(conversationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        eventProducer = mock(AgentEventProducer.class);

        sessionCacheService = mock(SessionCacheService.class);
        when(sessionCacheService.getContext(any())).thenReturn("");

        orderStatusTool = mock(AgentTool.class);
        when(orderStatusTool.name()).thenReturn("consultar_status_pedido");
        when(orderStatusTool.execute(any(), any())).thenReturn(
                new AgentTool.ToolResult(true, "Pedido CEA-000123 está ENTREGUE", null));

        LlmClient llmClient = new MockLlmClient();
        GuardrailService guardrailService = new GuardrailService(new PiiRedactor());

        agentService = new AgentService(
                llmClient,
                List.of(orderStatusTool),
                guardrailService,
                sessionCacheService,
                conversationRepository,
                eventProducer,
                8
        );
    }

    @Test
    void deveChamarToolDeStatusQuandoMensagemContemNumeroDePedido() {
        var result = agentService.handle("sess-1", "12345678900", "cadê meu pedido CEA-000123?");

        assertThat(result.toolCalled()).isEqualTo("consultar_status_pedido");
        assertThat(result.reply()).contains("ENTREGUE");
        verify(orderStatusTool).execute("12345678900", "CEA-000123");
        verify(eventProducer).publish(any());
    }

    @Test
    void devePedirNumeroDoPedidoQuandoMensagemNaoContemUm() {
        var result = agentService.handle("sess-2", "12345678900", "oi, bom dia");

        assertThat(result.toolCalled()).isNull();
        assertThat(result.reply()).contains("número do pedido");
    }

    @Test
    void devePersistirConversaNoMongo() {
        agentService.handle("sess-3", "12345678900", "status do CEA-000123");

        ArgumentCaptor<ConversationDocument> captor = ArgumentCaptor.forClass(ConversationDocument.class);
        verify(conversationRepository).save(captor.capture());
        assertThat(captor.getValue().getTurns()).hasSize(2);
    }
}
