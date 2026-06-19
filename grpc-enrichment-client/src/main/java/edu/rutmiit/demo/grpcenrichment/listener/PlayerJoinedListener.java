package edu.rutmiit.demo.grpcenrichment.listener;

import edu.rutmiit.demo.events.PlayerEvent;
import edu.rutmiit.demo.events.EventMetadata;
import edu.rutmiit.demo.grpc.MatchmakingAnalyticsServiceGrpc;
import edu.rutmiit.demo.grpc.PlayerMetricsRequest;
import edu.rutmiit.demo.grpc.PlayerMetricsResponse;
import edu.rutmiit.demo.grpcenrichment.publisher.EnrichmentEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PlayerJoinedListener {

    private static final Logger log = LoggerFactory.getLogger(PlayerJoinedListener.class);

    private final MatchmakingAnalyticsServiceGrpc.MatchmakingAnalyticsServiceBlockingStub analyticsStub;
    private final EnrichmentEventPublisher enrichmentPublisher;
    private final JsonMapper jsonMapper;

    public PlayerJoinedListener(
            MatchmakingAnalyticsServiceGrpc.MatchmakingAnalyticsServiceBlockingStub analyticsStub,
            EnrichmentEventPublisher enrichmentPublisher,
            JsonMapper jsonMapper) {
        this.analyticsStub = analyticsStub;
        this.enrichmentPublisher = enrichmentPublisher;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.enrichment.player-joined", messageConverter = "")
    public void handlePlayerJoined(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            JsonNode payloadNode = root.get("payload");
            PlayerEvent.Joined playerJoined = jsonMapper.treeToValue(
                    payloadNode, PlayerEvent.Joined.class);

            log.info("Получено событие player.joined: playerId={}, «{}», MMR={}, team={} [eventId={}]",
                    playerJoined.playerId(), playerJoined.username(),
                    playerJoined.rating(), playerJoined.team(),
                    metadata.eventId());
            String username = playerJoined.username();

            PlayerMetricsRequest grpcRequest = PlayerMetricsRequest.newBuilder()
                    .setPlayerId(playerJoined.playerId())
                    .setMmr(playerJoined.rating() != null ? playerJoined.rating() : 0)
                    .setTeam(playerJoined.team() != null ? playerJoined.team() : "")
                    .setRoomId(playerJoined.roomId() != null ? playerJoined.roomId() : 0)
                    .build();

            log.info("Вызов gRPC: MatchmakingAnalytics.AnalyzePlayerProfile(playerId={}, mmr={})",
                    playerJoined.playerId(), playerJoined.rating());

            PlayerMetricsResponse grpcResponse = analyticsStub.analyzePlayerProfile(grpcRequest);

            log.info("gRPC ответ получен: playerId={}, rankedTier={}",
                    grpcResponse.getPlayerId(), grpcResponse.getRankedTier());

            PlayerEvent.Enriched enrichedEvent = new PlayerEvent.Enriched(
                    grpcResponse.getPlayerId(),
                    username,
                    grpcResponse.getRankedTier()
            );

            enrichmentPublisher.publishEnriched(enrichedEvent);

            log.info("Игрок обогащён: playerId={}, «{}» → rankedTier={} [player.enriched отправлено]",
                    playerJoined.playerId(), username, grpcResponse.getRankedTier());

        } catch (io.grpc.StatusRuntimeException e) {
            log.error("gRPC ошибка при обогащении игрока: {} ({})",
                    e.getStatus().getDescription(), e.getStatus().getCode());
            throw new RuntimeException("gRPC-вызов завершился ошибкой", e);

        } catch (Exception e) {
            log.error("Ошибка обработки события player.joined: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие player.joined", e);
        }
    }
}