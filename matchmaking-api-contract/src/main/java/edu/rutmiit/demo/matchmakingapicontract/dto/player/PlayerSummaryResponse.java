package edu.rutmiit.demo.matchmakingapicontract.dto.player;

import com.fasterxml.jackson.annotation.JsonInclude;
import edu.rutmiit.demo.matchmakingapicontract.enums.PlayerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false) // не включаем HATEOAS-ссылки в сравнение equals
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "players", itemRelation = "player")
@Schema(description = "Краткая информация об игроке для лобби и комнат")
public class PlayerSummaryResponse extends RepresentationModel<PlayerSummaryResponse> {
    @Schema(description = "ID игрока", example = "1")
    Long id;

    @Schema(description = "Никнейм", example = "player#123")
    String username;

    @Schema(description = "Текущий рейтинг", example = "1240")
    Integer rating;

    @Schema(description = "Текущий статус игрока", example = "IN_ROOM")
    PlayerStatus status;

    @Schema(description = "Процент побед", example = "50.7")
    private final Double winRate;

}
