package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import com.fasterxml.jackson.annotation.JsonInclude;
import edu.rutmiit.demo.matchmakingapicontract.enums.RoomStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "roomSummaries", itemRelation = "roomSummary")
@Schema(description = "Информация о комнате (лобби) для списка всех комнат")
public class RoomSummaryResponse extends RepresentationModel<RoomSummaryResponse> {

    @Schema(description = "Уникальный идентификатор комнаты", example = "1")
    private final Long id;

    @Schema(description = "Название комнаты", example = "Ranked Match #123")
    private final String name;

    @Schema(description = "Регион создателя комнаты", example = "Moscow")
    private final String region;

    @Schema(description = "Текущий статус комнаты", example = "WAITING")
    private final RoomStatus status;

    @Schema(description = "Текущее количество игроков в комнате (Команда A)", example = "3")
    private final Integer currentPlayersCountTeamA;

    @Schema(description = "Текущее количество игроков в комнате (Команда Б)", example = "3")
    private final Integer currentPlayersCountTeamB;

    @Schema(description = "Текущее количество игроков в комнате", example = "7")
    private final Integer currentPlayers;
}