package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import com.fasterxml.jackson.annotation.JsonInclude;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerSummaryResponse;
import edu.rutmiit.demo.matchmakingapicontract.enums.RoomStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "rooms", itemRelation = "room")
@Schema(description = "Информация о комнате (лобби)")
public class RoomResponse extends RepresentationModel<RoomResponse> {

    @Schema(description = "Уникальный идентификатор комнаты", example = "1")
    private final Long id;

    @Schema(description = "Название комнаты", example = "Ranked Match #123")
    private final String name;

    @Schema(description = "ID создателя комнаты", example = "10")
    private final Long creatorId;

    @Schema(description = "Регион создателя комнаты", example = "Moscow")
    private final String region;

    @Schema(description = "Текущий статус комнаты", example = "WAITING")
    private final RoomStatus status;

    @Schema(description = "Текущее количество игроков в комнате (Команда A)", example = "7")
    private final Integer currentPlayersCountTeamA;

    @Schema(description = "Текущее количество игроков в комнате (Команда Б)", example = "7")
    private final Integer currentPlayersCountTeamB;

    @Schema(description = "Количество игроков, подтвердивших готовность", example = "5")
    private final Integer readyPlayersCount;

    @Schema(description = "Список игроков в комнате")
    private final List<PlayerSummaryResponse> playersTeamA;

    @Schema(description = "Список игроков в комнате")
    private final List<PlayerSummaryResponse> playersTeamB;

    @Schema(description = "Время создания комнаты")
    private final OffsetDateTime createdAt;

    @Schema(description = "Время последнего обновления состояния комнаты")
    private final OffsetDateTime updatedAt;
}
