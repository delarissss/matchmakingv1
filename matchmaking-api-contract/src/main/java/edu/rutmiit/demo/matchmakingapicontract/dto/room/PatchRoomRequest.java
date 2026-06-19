package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на частичное обновление комнаты (PATCH). "
        + "Непереданные поля (null) остаются без изменений.")
public record PatchRoomRequest(

        @Schema(description = "ID игрока, который инициирует обновление (должен быть создателем)",
                example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "ID игрока обязателен")
        Long playerId,

        @Schema(description = "Новое название комнаты")
        @Size(max = 50, message = "Название не может превышать 50 символов")
        String name
) {}