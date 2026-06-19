package edu.rutmiit.demo.demorest.event;

import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.PlayerEvent;
import edu.rutmiit.demo.events.RoutingKeys;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PlayerEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(PlayerEventPublisher.class);
    private static final String SOURCE = "demo-rest";

    private final RabbitTemplate rabbitTemplate;

    public PlayerEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    public void publishJoined(PlayerResponse player, Long roomId, String team) {
        var event = new PlayerEvent.Joined(
                player.getId(),
                player.getUsername(),
                player.getRating(),
                roomId,
                team
        );
        send(RoutingKeys.PLAYER_JOINED, event);
    }

    public void publishLeft(PlayerResponse player, Long roomId, String reason) {
        var event = new PlayerEvent.Left(
                player.getId(),
                player.getUsername(),
                roomId,
                reason
        );
        send(RoutingKeys.PLAYER_LEFT, event);
    }

    public void publishMmrChanged(PlayerResponse player, int oldMmr, int mmrDelta,
                                  String reason, Long roomId) {
        var event = new PlayerEvent.MmrChanged(
                player.getId(),
                player.getUsername(),
                oldMmr,
                player.getRating(),
                mmrDelta,
                reason,
                roomId
        );
        send(RoutingKeys.PLAYER_MMR_CHANGED, event);
    }
    private void send(String routingKey, PlayerEvent event) {
        try {
            EventEnvelope<PlayerEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}
