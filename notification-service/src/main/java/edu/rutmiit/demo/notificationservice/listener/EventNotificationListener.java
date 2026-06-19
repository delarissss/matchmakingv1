package edu.rutmiit.demo.notificationservice.listener;

import edu.rutmiit.demo.events.EventMetadata;
import edu.rutmiit.demo.events.PlayerEvent;
import edu.rutmiit.demo.events.RoomEvent;
import edu.rutmiit.demo.notificationservice.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Слушатель всех доменных событий из RabbitMQ.
 *
 * Получает события из очереди q.notifications.all (binding "#"),
 * формирует человекочитаемое JSON-уведомление и рассылает
 * всем подключённым WebSocket-клиентам через NotificationWebSocketHandler.
 *
 * Дедупликация — по eventId (на случай повторной доставки RabbitMQ).
 *
 * Обрабатывает 9 типов событий матчмейкинга:
 *  - player.joined       → 🟢 Игрок присоединился к лобби
 *  - player.left         → 🟡 Игрок покинул лобби
 *  - player.enriched     → 🔵 Игроку присвоен ранг (результат gRPC)
 *  - player.mmr_changed  → 🟢/🟡 Изменение MMR после матча
 *  - room.created        → 🟢 Создано новое лобби
 *  - room.status_changed → 🟣/🔵 Смена статуса лобби
 *  - room.match_started  → 🔴 Матч начался!
 *  - room.finished       → 🔵 Матч завершён
 *  - room.disbanded      → 🟡 Лобби распущено
 */
@Component
public class EventNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(EventNotificationListener.class);

    private final NotificationWebSocketHandler webSocketHandler;
    private final JsonMapper jsonMapper;

    /** Набор обработанных eventId для дедупликации. */
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    public EventNotificationListener(NotificationWebSocketHandler webSocketHandler,
                                     JsonMapper jsonMapper) {
        this.webSocketHandler = webSocketHandler;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.notifications.all", messageConverter = "")
    public void handleEvent(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);
            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            if (!processedEventIds.add(metadata.eventId())) {
                log.warn("Дубликат уведомления пропущен: eventId={}", metadata.eventId());
                return;
            }
            JsonNode payloadNode = root.get("payload");
            String title = buildTitle(metadata.eventType(), payloadNode);
            String description = buildDescription(metadata.eventType(), payloadNode);
            String icon = resolveIcon(metadata.eventType());
            String level = resolveLevel(metadata.eventType(), payloadNode);
            String notificationJson = jsonMapper.writeValueAsString(
                    new NotificationPayload(
                            "NOTIFICATION",
                            metadata.eventId(),
                            metadata.eventType(),
                            title,
                            description,
                            icon,
                            level,
                            metadata.source(),
                            metadata.timestamp().toString(),
                            Instant.now().toString()
                    )
            );
            webSocketHandler.broadcast(notificationJson);

            log.info("[NOTIFY] {} | {} (клиентов: {})",
                    metadata.eventType(), description, webSocketHandler.getActiveConnectionCount());

        } catch (Exception e) {
            log.error("Ошибка обработки события для уведомлений: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }
    private String buildTitle(String eventType, JsonNode payload) {
        return switch (eventType) {
            case "player.joined"       -> "Игрок присоединился";
            case "player.left"         -> "Игрок покинул лобби";
            case "player.enriched"     -> "Присвоен ранг";
            case "player.mmr_changed"  -> {
                try {
                    PlayerEvent.MmrChanged e = jsonMapper.treeToValue(payload, PlayerEvent.MmrChanged.class);
                    yield "VICTORY".equals(e.reason()) ? "Победа! MMR повышен" : "Поражение. MMR понижен";
                } catch (Exception ex) {
                    yield "Изменение MMR";
                }
            }
            case "room.created"        -> "Создано лобби";
            case "room.status_changed" -> {
                try {
                    RoomEvent.StatusChanged e = jsonMapper.treeToValue(payload, RoomEvent.StatusChanged.class);
                    yield "READY".equals(e.newStatus())
                            ? "Лобби заполнено"
                            : "Смена статуса лобби";
                } catch (Exception ex) {
                    yield "Смена статуса лобби";
                }
            }
            case "room.match_started"  -> "Матч начался!";
            case "room.finished"       -> "Матч завершён";
            case "room.disbanded"      -> "Лобби распущено";
            default                    -> "Событие: " + eventType;
        };
    }

    private String buildDescription(String eventType, JsonNode payload) {
        try {
            return switch (eventType) {
                case "player.joined" -> {
                    PlayerEvent.Joined e = jsonMapper.treeToValue(payload, PlayerEvent.Joined.class);
                    yield "Игрок «%s» (MMR: %d) выбрал Team %s и присоединился к лобби %d".formatted(
                            e.username(), e.rating(), e.team(), e.roomId());
                }
                case "player.left" -> {
                    PlayerEvent.Left e = jsonMapper.treeToValue(payload, PlayerEvent.Left.class);
                    String reasonText = "ROOM_DISBANDED".equals(e.reason())
                            ? "лобби распущено"
                            : "покинул лобби";
                    yield "Игрок «%s» %s %d (%s)".formatted(
                            e.username(), reasonText, e.roomId(), e.reason());
                }
                case "player.enriched" -> {
                    PlayerEvent.Enriched e = jsonMapper.treeToValue(payload, PlayerEvent.Enriched.class);
                    yield "Игроку «%s» присвоен ранг: %s".formatted(
                            e.username(), e.rankedTier());
                }
                case "player.mmr_changed" -> {
                    PlayerEvent.MmrChanged e = jsonMapper.treeToValue(payload, PlayerEvent.MmrChanged.class);
                    yield "MMR игрока «%s»: %d → %d (%+d, %s)".formatted(
                            e.username(), e.oldMmr(), e.newMmr(), e.mmrDelta(), e.reason());
                }
                case "room.created" -> {
                    RoomEvent.Created e = jsonMapper.treeToValue(payload, RoomEvent.Created.class);
                    yield "Создано лобби «%s» (создатель: %d, регион: %s)".formatted(
                            e.name(), e.creatorId(), e.region());
                }
                case "room.status_changed" -> {
                    RoomEvent.StatusChanged e = jsonMapper.treeToValue(payload, RoomEvent.StatusChanged.class);
                    if ("READY".equals(e.newStatus())) {
                        yield "Лобби «%s» заполнено. Ожидание подтверждения готовности...".formatted(e.name());
                    }
                    yield "Лобби «%s»: %s → %s".formatted(
                            e.name(), e.oldStatus(), e.newStatus());
                }
                case "room.match_started" -> {
                    RoomEvent.MatchStarted e = jsonMapper.treeToValue(payload, RoomEvent.MatchStarted.class);
                    yield "Матч начался в лобби «%s»! Team A vs Team B".formatted(e.name());
                }
                case "room.finished" -> {
                    RoomEvent.Finished e = jsonMapper.treeToValue(payload, RoomEvent.Finished.class);
                    yield "Матч завершён в лобби «%s», победила Team %s (MMR %+d)".formatted(
                            e.name(), e.winningTeam(), e.mmrChange());
                }
                case "room.disbanded" -> {
                    RoomEvent.Disbanded e = jsonMapper.treeToValue(payload, RoomEvent.Disbanded.class);
                    yield "Лобби «%s» распущено (игроков: %d)".formatted(
                            e.name(), e.totalPlayers());
                }
                default -> "Неизвестное событие: " + eventType;
            };
        } catch (Exception e) {
            return "Событие " + eventType + " (ошибка парсинга)";
        }
    }

    private String resolveIcon(String eventType) {
        return switch (eventType) {
            case "player.joined"       -> "user-plus";
            case "player.left"         -> "user-remove";
            case "player.enriched"     -> "analytics";
            case "player.mmr_changed"  -> "mmr-change";
            case "room.created"        -> "room-plus";
            case "room.status_changed" -> "room-status";
            case "room.match_started"  -> "match-start";
            case "room.finished"       -> "match-end";
            case "room.disbanded"      -> "room-remove";
            default                    -> "bell";
        };
    }


    private String resolveLevel(String eventType, JsonNode payload) {
        return switch (eventType) {
            case "player.joined"       -> "success";
            case "player.left"         -> "warning";
            case "player.enriched"     -> "info";
            case "player.mmr_changed"  -> {
                try {
                    PlayerEvent.MmrChanged e = jsonMapper.treeToValue(payload, PlayerEvent.MmrChanged.class);
                    yield "VICTORY".equals(e.reason()) ? "success" : "warning";
                } catch (Exception ex) {
                    yield "info";
                }
            }
            case "room.created"        -> "success";
            case "room.status_changed" -> {
                try {
                    RoomEvent.StatusChanged e = jsonMapper.treeToValue(payload, RoomEvent.StatusChanged.class);
                    yield "READY".equals(e.newStatus()) ? "purple" : "info";
                } catch (Exception ex) {
                    yield "info";
                }
            }
            case "room.match_started"  -> "danger";
            case "room.finished"       -> "info";
            case "room.disbanded"      -> "warning";
            default                    -> "info";
        };
    }

    record NotificationPayload(
            String type,
            String eventId,
            String eventType,
            String title,
            String description,
            String icon,
            String level,
            String source,
            String eventTimestamp,
            String receivedAt
    ) {}
}