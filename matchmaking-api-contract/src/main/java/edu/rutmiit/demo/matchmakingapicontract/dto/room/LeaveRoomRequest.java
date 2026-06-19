package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на выход игрока из комнаты")
public record LeaveRoomRequest(
        @Schema(description = "ID игрока, который покидает комнату", example = "42", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "ID игрока обязателен")
        Long playerId
) {}
