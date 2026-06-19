package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import edu.rutmiit.demo.matchmakingapicontract.enums.TeamType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Запрос на присоединение игрока к комнате")
public record JoinRoomRequest(
        @Schema(description = "ID игрока, который присоединяется", example = "42", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "ID игрока обязателен")
        Long playerId,

        @Schema(description = "Тип команды А или Б", example = "A")
        @NotNull(message = "Команда обязательна") TeamType team
) {}
