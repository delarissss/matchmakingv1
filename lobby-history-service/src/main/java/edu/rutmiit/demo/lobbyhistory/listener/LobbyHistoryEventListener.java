package edu.rutmiit.demo.lobbyhistory.listener;

import edu.rutmiit.demo.events.EventMetadata;
import edu.rutmiit.demo.events.PlayerEvent;
import edu.rutmiit.demo.events.RoomEvent;
import edu.rutmiit.demo.lobbyhistory.model.LobbyRecord;
import edu.rutmiit.demo.lobbyhistory.storage.LobbyHistoryStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Component
public class LobbyHistoryEventListener {

    private static final Logger log = LoggerFactory.getLogger(LobbyHistoryEventListener.class);

    private final LobbyHistoryStorage historyStorage;
    private final JsonMapper jsonMapper;

    public LobbyHistoryEventListener(LobbyHistoryStorage historyStorage, JsonMapper jsonMapper) {
        this.historyStorage = historyStorage;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.history.events", messageConverter = "")
    public void handleEvent(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);
            if (historyStorage.isDuplicate(metadata.eventId())) {
                log.warn("Дубликат события пропущен: eventId={}", metadata.eventId());
                return;
            }
            JsonNode payloadNode = root.get("payload");
            String description = buildDescription(metadata.eventType(), payloadNode);

            LobbyRecord entry = historyStorage.save(new LobbyRecord(
                    0,
                    metadata.eventId(),
                    metadata.eventType(),
                    metadata.source(),
                    metadata.timestamp(),
                    Instant.now(),
                    description
            ));

            log.info("[HISTORY #{}] {} | {}", entry.sequenceNumber(), metadata.eventType(), description);

        } catch (Exception e) {
            log.error("Ошибка обработки события: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    private String buildDescription(String eventType, JsonNode payloadNode) throws Exception {
        return switch (eventType) {
            case "room.created" -> {
                RoomEvent.Created e = jsonMapper.treeToValue(payloadNode, RoomEvent.Created.class);
                yield String.format("Создано лобби «%s» (создатель: %d, регион: %s)",
                        e.name(), e.creatorId(), e.region());
            }
            case "room.status_changed" -> {
                RoomEvent.StatusChanged e = jsonMapper.treeToValue(payloadNode, RoomEvent.StatusChanged.class);
                yield String.format("Лобби «%s»: статус %s → %s",
                        e.name(), e.oldStatus(), e.newStatus());
            }
            case "room.match_started" -> {
                RoomEvent.MatchStarted e = jsonMapper.treeToValue(payloadNode, RoomEvent.MatchStarted.class);
                yield String.format("Матч начат в лобби «%s»", e.name());
            }
            case "room.finished" -> {
                RoomEvent.Finished e = jsonMapper.treeToValue(payloadNode, RoomEvent.Finished.class);
                yield String.format("Матч завершён в лобби «%s», победила команда %s (MMR %+d)",
                        e.name(), e.winningTeam(), e.mmrChange());
            }
            case "room.disbanded" -> {
                RoomEvent.Disbanded e = jsonMapper.treeToValue(payloadNode, RoomEvent.Disbanded.class);
                yield String.format("Лобби «%s» распущено (игроков: %d)",
                        e.name(), e.totalPlayers());
            }
            case "player.joined" -> {
                PlayerEvent.Joined e = jsonMapper.treeToValue(payloadNode, PlayerEvent.Joined.class);
                yield String.format("Игрок «%s» (MMR: %d) вошёл в лобби %d, команда %s",
                        e.username(), e.rating(), e.roomId(), e.team());
            }
            case "player.left" -> {
                PlayerEvent.Left e = jsonMapper.treeToValue(payloadNode, PlayerEvent.Left.class);
                yield String.format("Игрок «%s» покинул лобби %d (%s)",
                        e.username(), e.roomId(), e.reason());
            }
            case "player.enriched" -> {
                PlayerEvent.Enriched e = jsonMapper.treeToValue(payloadNode, PlayerEvent.Enriched.class);
                yield String.format("Игроку «%s» присвоен ранг: %s",
                        e.username(), e.rankedTier());
            }
            case "player.mmr_changed" -> {
                PlayerEvent.MmrChanged e = jsonMapper.treeToValue(payloadNode, PlayerEvent.MmrChanged.class);
                yield String.format("MMR игрока «%s»: %d → %d (%+d, %s)",
                        e.username(), e.oldMmr(), e.newMmr(), e.mmrDelta(), e.reason());
            }
            default -> "Неизвестное событие: " + eventType;
        };
    }
}
