package edu.rutmiit.demo.matchmakingapicontract.dto.player;

import edu.rutmiit.demo.matchmakingapicontract.validator.ValidPlayerTag;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Полное обновление профиля игрока (PUT)")
public record UpdatePlayerRequest (
        @Schema(description = "Имя игрока",
                example = "player#123",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Имя игрока не может быть пустым")
        @Size(max = 25, message = "Имя игрока не может превышать 100 символов")
        @ValidPlayerTag
        String username,

        @Schema(description = "Регион",
                example = "Moscow",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Регион игрока не может быть пустым")
        String region
)
{}