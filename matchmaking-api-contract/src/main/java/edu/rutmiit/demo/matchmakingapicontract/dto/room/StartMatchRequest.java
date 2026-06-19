package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на запуск матча")
public record StartMatchRequest(
        @Schema(description = "ID игрока (создателя), запускающего матч", example = "42", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "ID игрока обязателен")
        Long playerId
) {}
