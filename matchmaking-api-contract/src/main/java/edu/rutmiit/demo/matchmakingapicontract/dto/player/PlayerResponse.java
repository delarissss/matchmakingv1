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
@Schema(description = "Информация об игроке")
public class PlayerResponse  extends RepresentationModel<PlayerResponse> {
    @Schema(description = "Уникальный идентификатор игрока", example = "123")
    private final Long id;

    @Schema(description = "Имя игрока", example = "player#123")
    private final String username;

    @Schema(description = "Регион игрока", example = "Moscow-1")
    private final String region;

    @Schema(description = "Рейтинг игрока (MMR)", example = "1234")
    private final Integer rating;

    @Schema(description = "Текущий статус", example = "IN_MATCH")
    private final PlayerStatus status;

    @Schema(description = "Количество сыгранных матчей", example = "42")
    private final Integer matchesPlayed;

    @Schema(description = "Количество побед", example = "28")
    private final Integer wins;

    @Schema(description = "Процент побед", example = "50.7")
    private final Double winRate;
}
