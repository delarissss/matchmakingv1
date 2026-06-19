package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на полное обновление комнаты (PUT)")
public record UpdateRoomRequest(
        @Schema(description = "ID игрока, который инициирует обновление (должен быть создателем)",
                example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "ID игрока обязателен")
        Long playerId,

        @Schema(description = "Название комнаты", example = "Updated Lobby Name", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название комнаты не может быть пустым")
        @Size(max = 50, message = "Название не может превышать 50 символов")
        String name
) {}
