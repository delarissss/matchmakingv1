package edu.rutmiit.demo.demorest.event;

import edu.rutmiit.demo.matchmakingapicontract.dto.room.RoomResponse;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoomEvent;
import edu.rutmiit.demo.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RoomEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(RoomEventPublisher.class);
    private static final String SOURCE = "demo-rest";

    private final RabbitTemplate rabbitTemplate;

    public RoomEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(RoomResponse room) {
        var event = new RoomEvent.Created(
                room.getId(),
                room.getName(),
                room.getCreatorId(),
                room.getRegion()
        );
        send(RoutingKeys.ROOM_CREATED, event);  // "mm.room.created"
    }

    /**
     * Публикует событие смены статуса лобби.
     */
    public void publishStatusChanged(RoomResponse room, String oldStatus, String newStatus) {
        var event = new RoomEvent.StatusChanged(
                room.getId(),
                room.getName(),
                oldStatus,
                newStatus,
                room.getCreatorId()
        );
        send(RoutingKeys.ROOM_STATUS_CHANGED, event);
    }

    /**
     * Публикует событие распада лобби.
     */
    public void publishDisbanded(RoomResponse room, int totalPlayers) {
        var event = new RoomEvent.Disbanded(
                room.getId(),
                room.getName(),
                room.getCreatorId(),
                totalPlayers
        );
        send(RoutingKeys.ROOM_DISBANDED, event);
    }

    /**
     * Публикует событие начала матча.
     */
    public void publishMatchStarted(RoomResponse room) {
        var event = new RoomEvent.MatchStarted(
                room.getId(),
                room.getName(),
                room.getCreatorId()
        );
        send(RoutingKeys.ROOM_MATCH_STARTED, event);
    }

    /**
     * Отправляет событие в RabbitMQ, обёрнутое в EventEnvelope.
     */
    private void send(String routingKey, RoomEvent event) {
        try {
            EventEnvelope<RoomEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие комнаты отправлено: {} [roomId={}, eventId={}]",
                    routingKey,
                    envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
    /**
     * Публикует событие завершения матча с результатом.
     */
    public void publishFinished(RoomResponse room, String winningTeam, int mmrChange) {
        var event = new RoomEvent.Finished(
                room.getId(),
                room.getName(),
                room.getCreatorId(),
                winningTeam,
                mmrChange
        );
        send(RoutingKeys.ROOM_FINISHED, event);
    }
}
