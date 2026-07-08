package com.cea.eval.cost;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Consome cada turno do agente e acumula uso de tokens por modelo/dia — a
 * base do "FinOps de IA" citado na vaga: sem isso, custo de inferência só
 * aparece na fatura da AWS no fim do mês, tarde demais para agir.
 */
@Component
public class CostTrackingConsumer {

    private static final Logger log = LoggerFactory.getLogger(CostTrackingConsumer.class);
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final DailyModelUsageRepository repository;

    public CostTrackingConsumer(DailyModelUsageRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "agent.events")
    public void consume(AgentEventPayload event) {
        try {
            String day = (event.timestamp() != null ? event.timestamp().toLocalDate() : LocalDate.now())
                    .format(DAY_FORMAT);
            String id = day + ":" + event.modelName();

            DailyModelUsage usage = repository.findById(id)
                    .orElseGet(() -> new DailyModelUsage(day, event.modelName()));
            usage.accumulate(event);
            repository.save(usage);
        } catch (Exception e) {
            log.error("Falha ao processar evento de custo do agente: {}", e.getMessage(), e);
        }
    }
}
