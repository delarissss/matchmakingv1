package edu.rutmiit.demo.grpcenrichment.publisher;

import edu.rutmiit.demo.events.PlayerEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EnrichmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EnrichmentEventPublisher.class);
    private static final String SOURCE = "grpc-enrichment-client";

    private final RabbitTemplate rabbitTemplate;

    public EnrichmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Публикует событие player.enriched с результатами gRPC-аналитики.
     */
    public void publishEnriched(PlayerEvent.Enriched enrichedEvent) {
        try {
            EventEnvelope<PlayerEvent> envelope = EventEnvelope.wrap(
                    enrichedEvent, SOURCE, RoutingKeys.PLAYER_ENRICHED);

            rabbitTemplate.convertAndSend(
                    RoutingKeys.EXCHANGE,
                    RoutingKeys.PLAYER_ENRICHED,
                    envelope);

            log.info("Событие отправлено: {} [playerId={}, «{}», rankedTier={}, eventId={}]",
                    RoutingKeys.PLAYER_ENRICHED,
                    enrichedEvent.playerId(),
                    enrichedEvent.username(),
                    enrichedEvent.rankedTier(),
                    envelope.metadata().eventId());

        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}",
                    RoutingKeys.PLAYER_ENRICHED, e.getMessage());
        }
    }
}