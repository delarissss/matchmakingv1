package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import edu.rutmiit.demo.matchmakingapicontract.enums.TeamType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на завершение матча и начисление MMR")
public record FinishMatchRequest(
        @Schema(description = "ID игрока (создателя), завершающего матч",
                example = "42", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "ID игрока обязателен")
        Long playerId,

        @Schema(description = "Победившая команда: A или B",
                example = "A", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Победившая команда обязательна")
        TeamType winningTeam
) {}