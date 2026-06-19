package edu.rutmiit.demo.matchmakingapicontract.dto.player;

import edu.rutmiit.demo.matchmakingapicontract.validator.ValidPlayerTag;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запрос на создание или полное обновление игрока")
public record CreatePlayerRequest(
        @Schema(description = "Имя игрока", example = "player#123", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Имя игрока не может быть пустым")
        @ValidPlayerTag
        String username,

        @Schema(description = "Регион", example = "Moscow", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Регион игрока не может быть пустым")
        String region
) {
}
